import { HttpStatusCode } from "axios";
import axiosClient, { refreshSession } from "./axiosClient";

const SSE_EVENT_SEPARATOR = "\n\n";

const readCookie = (cookieName) => {
    const cookie = document.cookie.split("; ").find(entry => entry.startsWith(`${cookieName}=`));
    return cookie ? decodeURIComponent(cookie.slice(cookieName.length + 1)) : "";
};

const postStreamChat = (conversationId, prompt, documentIds) =>
    fetch(`/api${conversationPath(conversationId)}/messages/stream`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            Accept: "text/event-stream, application/json",
            "X-XSRF-TOKEN": readCookie("XSRF-TOKEN"),
        },
        body: JSON.stringify({ prompt, documentIds })
    });

const toResponseError = (status, data) => Object.assign(new Error("stream chat failed"), {
    response: {
        status,
        data
    }
})

const parseSseEvent = (rawEvent) => {
    const lines = rawEvent.split("\n");
    const name = lines.find(line => line.startsWith("event:"))?.slice("event:".length).trim() ?? "message";
    const data = lines
        .filter(line => line.startsWith("data:"))
        .map(line => line.slice("data:".length).replace(/^ /, ""))
        .join("\n");
    return {
        name,
        data: JSON.parse(data)
    };
}

async function* readSseEvents(body) {
    const reader = body.pipeThrough(new TextDecoderStream()).getReader();
    let buffer = "";
    while (true) {
        const { value, done } = await reader.read();
        if (done) {
            return;
        }
        buffer += value.replaceAll("\r\n", "\n");
        const rawEvents = buffer.split(SSE_EVENT_SEPARATOR);
        buffer = rawEvents.pop();
        yield* rawEvents.filter(rawEvent => rawEvent.trim()).map(parseSseEvent);
    }
}

const openStreamChat = async (conversationId, prompt, documentIds) => {
    const response = await postStreamChat(conversationId, prompt, documentIds);
    if (response.status !== HttpStatusCode.Unauthorized) {
        return response;
    }
    await refreshSession();
    return postStreamChat(conversationId, prompt, documentIds);
};

export const streamChat = async (conversationId, prompt, documentIds, onToken) => {
    const response = await openStreamChat(conversationId, prompt, documentIds);
    if (!response.ok) {
        throw toResponseError(response.status, await response.json().catch(() => null));
    }
    for await (const event of readSseEvents(response.body)) {
        if (event.name === "token") {
            onToken(event.data.content);
        } else if (event.name === "done") {
            return event.data;
        } else if (event.name === "error") {
            throw toResponseError(event.data.status, event.data);
        }
    }
    throw toResponseError(HttpStatusCode.InternalServerError, null);
};

export const conversationPath = (conversationId) => `/conversations/${encodeURIComponent(conversationId)}`;

export const createConversation = () => {
    return axiosClient.post("/conversations");
};

export const getConversationList = () => {
    return axiosClient.get("/conversations");
};

export const updateConversationTitle = (conversationId, newTitle) => {
    return axiosClient.patch(conversationPath(conversationId), { title: newTitle });
};

export const getConversationChatHistory = (conversationId) => {
    return axiosClient.get(conversationPath(conversationId));
};

export const deleteChatHistory = (conversationId) => {
    return axiosClient.delete(`${conversationPath(conversationId)}/messages`);
};

export const deleteConversation = (conversationId) => {
    return axiosClient.delete(conversationPath(conversationId));
};

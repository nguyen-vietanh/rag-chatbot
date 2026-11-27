import axiosClient from "./axiosClient";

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

export const chat = (conversationId, prompt, documentIds) => {
    return axiosClient.post(`${conversationPath(conversationId)}/messages`, { prompt, documentIds });
};

export const deleteChatHistory = (conversationId) => {
    return axiosClient.delete(`${conversationPath(conversationId)}/messages`);
};

export const deleteConversation = (conversationId) => {
    return axiosClient.delete(conversationPath(conversationId));
};

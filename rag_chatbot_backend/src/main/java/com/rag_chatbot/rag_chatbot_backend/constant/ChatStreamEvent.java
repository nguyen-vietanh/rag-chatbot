package com.rag_chatbot.rag_chatbot_backend.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ChatStreamEvent {
    public static final String TOKEN = "token";
    public static final String DONE = "done";
    public static final String ERROR = "error";
}

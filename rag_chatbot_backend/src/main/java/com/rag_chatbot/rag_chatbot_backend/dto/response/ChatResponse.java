package com.rag_chatbot.rag_chatbot_backend.dto.response;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChatResponse {
    MessageResponse userMessage;
    MessageResponse assistantMessage;
}

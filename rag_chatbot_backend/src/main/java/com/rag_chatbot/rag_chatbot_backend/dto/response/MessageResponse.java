package com.rag_chatbot.rag_chatbot_backend.dto.response;

import java.time.Instant;
import java.util.List;

import com.rag_chatbot.rag_chatbot_backend.constant.MessageType;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MessageResponse {
    Long id;
    String content;
    MessageType type;
    Instant createdAt;
    List<CitationResponse> citations;

    @Getter
    @Builder
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class CitationResponse {
        Long id;
        String document;
        String content;
        Long page;
    }
}

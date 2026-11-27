package com.rag_chatbot.rag_chatbot_backend.dto.response;

import java.time.Instant;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ErrorResponse<T> {
    Integer status;

    @Builder.Default
    Boolean success = false;

    String message;
    String code;
    T detail;
    String path;
    String method;
    Instant timestamp;
}

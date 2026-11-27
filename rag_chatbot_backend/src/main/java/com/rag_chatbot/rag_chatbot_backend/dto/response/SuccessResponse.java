package com.rag_chatbot.rag_chatbot_backend.dto.response;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SuccessResponse<T> {
    Integer status;

    @Builder.Default
    Boolean success = true;

    String message;
    T data;
}

package com.rag_chatbot.rag_chatbot_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConversationRequest {

    @NotBlank(message = "BLANK_TITLE: title must not be blank")
    @Size(max = 100, message = "TITLE_LENGTH_LIMIT_EXCEEDED: title length must not exceed {max} characters")
    String title;
}

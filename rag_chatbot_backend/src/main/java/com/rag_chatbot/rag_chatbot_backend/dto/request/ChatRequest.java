package com.rag_chatbot.rag_chatbot_backend.dto.request;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChatRequest {

    @NotBlank(message = "BLANK_PROMPT: prompt must not be blank")
    @Size(max = 4000, message = "PROMPT_LENGTH_LIMIT_EXCEEDED: prompt length must not exceed {max} characters")
    String prompt;

    @NotEmpty(message = "EMPTY_DOCUMENT_SELECTION: at least one document must be selected")
    Set<Long> documentIds;
}

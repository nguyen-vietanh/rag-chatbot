package com.rag_chatbot.rag_chatbot_backend.dto.response;

import java.util.ArrayList;
import java.util.List;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Builder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DocumentListResponse {
    @Builder.Default
    List<DocumentResponse> documents = new ArrayList<>();
}

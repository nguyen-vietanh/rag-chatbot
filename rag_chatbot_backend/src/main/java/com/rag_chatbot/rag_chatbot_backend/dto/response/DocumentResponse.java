package com.rag_chatbot.rag_chatbot_backend.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.rag_chatbot.rag_chatbot_backend.constant.DocumentStatus;
import com.rag_chatbot.rag_chatbot_backend.entity.DocumentMetadata;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DocumentResponse {
    Long id;
    String name;
    Long size;
    String mime;
    String extension;
    Set<String> required;
    DocumentStatus status;
    Instant createdAt;
    String checksum;
    Set<String> supported;
    List<DocumentResponse> files;

    public static DocumentResponse fromDocumentMetadata(DocumentMetadata documentMetadata) {
        return DocumentResponse.builder()
            .id(documentMetadata.getId())
            .name(documentMetadata.getName())
            .extension(documentMetadata.getExtension())
            .mime(documentMetadata.getMime())
            .size(documentMetadata.getSize())
            .status(documentMetadata.getStatus())
            .createdAt(documentMetadata.getCreatedAt())
            .build();
    }
}

package com.rag_chatbot.rag_chatbot_backend.service.document;

import java.util.Collection;
import java.util.stream.Collectors;

import com.rag_chatbot.rag_chatbot_backend.constant.VectorStoreMetadata;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DocumentVectorFilterUtils {

    public static String createDocumentIdFilter(Collection<Long> documentIds) {
        String quotedDocumentIds = documentIds.stream()
            .map(documentId -> "'" + documentId + "'")
            .collect(Collectors.joining(", "));
        return VectorStoreMetadata.DOCUMENT_ID + " in [" + quotedDocumentIds + "]";
    }
}

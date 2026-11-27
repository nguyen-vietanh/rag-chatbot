package com.rag_chatbot.rag_chatbot_backend.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class VectorStoreMetadata {
    public static final String DOCUMENT_ID = "documentId";
    public static final String ORIGINAL_DOCUMENT_NAME = "originalDocumentName";
    public static final String PAGE_NUMBER = "page_number";
}

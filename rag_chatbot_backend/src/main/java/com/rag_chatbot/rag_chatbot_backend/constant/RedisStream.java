package com.rag_chatbot.rag_chatbot_backend.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RedisStream {
    public static final String VERIFICATION_EMAIL = "stream:verification-email";
    public static final String DOCUMENT_INGESTION = "stream:document-ingestion";
    public static final String DOCUMENT_CLEANUP = "stream:document-cleanup";

    public static final String CONSUMER_GROUP = "rag-chatbot-backend";
    public static final String CONSUMER_NAME = "backend-1";

    public static final String FIELD_EMAIL = "email";
    public static final String FIELD_TOKEN_RAW = "tokenRaw";
    public static final String FIELD_DOCUMENT_IDS = "documentIds";
    public static final String FIELD_DOCUMENT_PATHS = "documentPaths";
}

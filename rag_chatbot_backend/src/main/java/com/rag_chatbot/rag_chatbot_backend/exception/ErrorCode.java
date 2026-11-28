package com.rag_chatbot.rag_chatbot_backend.exception;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ErrorCode {
    public static final String VALIDATION_ERROR = "VALIDATION_ERROR";
    public static final String EMAIL_ALREADY_REGISTERED = "EMAIL_ALREADY_REGISTERED";
    public static final String COMPROMISED_PASSWORD = "COMPROMISED_PASSWORD";
    public static final String EMAIL_VERIFICATION_TOKEN_NOT_FOUND = "EMAIL_VERIFICATION_TOKEN_NOT_FOUND";
    public static final String EMAIL_VERIFICATION_TOKEN_EXPIRED = "EMAIL_VERIFICATION_TOKEN_EXPIRED";
    public static final String AUTHENTICATION_ERROR = "AUTHENTICATION_ERROR";
    public static final String EMAIL_NOT_VERIFIED = "EMAIL_NOT_VERIFIED";
    public static final String REFRESH_TOKEN_NOT_FOUND = "REFRESH_TOKEN_NOT_FOUND";
    public static final String REFRESH_TOKEN_ALREADY_REVOKED = "REFRESH_TOKEN_ALREADY_REVOKED";
    public static final String REFRESH_TOKEN_EXPIRED = "REFRESH_TOKEN_EXPIRED";
    public static final String MISSING_REQUIRED_REQUEST_PART = "MISSING_REQUIRED_REQUEST_PART";
    public static final String PER_UPLOAD_LIMIT_EXCEED = "PER_UPLOAD_LIMIT_EXCEED";
    public static final String DUPLICATE_DOCUMENT_SUBMITTED = "DUPLICATE_DOCUMENT_SUBMITTED";
    public static final String TOTAL_SIZE_LIMIT_EXCEED = "TOTAL_SIZE_LIMIT_EXCEED";
    public static final String EMPTY_FILE_SUBMITTED = "EMPTY_FILE_SUBMITTED";
    public static final String FILE_SIZE_LIMIT_EXCEED = "FILE_SIZE_LIMIT_EXCEED";
    public static final String BLANK_FILENAME = "BLANK_FILENAME";
    public static final String BLANK_FILE_EXTENSION = "BLANK_FILE_EXTENSION";
    public static final String UNSUPPORTED_MIME_TYPE = "UNSUPPORTED_MIME_TYPE";
    public static final String INVALID_FILE_EXTENSION = "INVALID_FILE_EXTENSION";
    public static final String DUPLICATE_DOCUMENT_UPLOADED = "DUPLICATE_DOCUMENT_UPLOADED";
    public static final String MULTIPART_REQUEST_PARSED_FAILED = "MULTIPART_REQUEST_PARSED_FAILED";
    public static final String MAX_UPLOAD_SIZE_EXCEEDED = "MAX_UPLOAD_SIZE_EXCEEDED";
    public static final String CONVERSATION_NOT_FOUND = "CONVERSATION_NOT_FOUND";
    public static final String INVALID_DOCUMENT_SELECTION = "INVALID_DOCUMENT_SELECTION";
    public static final String DOCUMENT_NOT_FOUND = "DOCUMENT_NOT_FOUND";
    public static final String DOCUMENT_STILL_PROCESSING = "DOCUMENT_STILL_PROCESSING";
    public static final String CHAT_STREAM_FAILED = "CHAT_STREAM_FAILED";
}

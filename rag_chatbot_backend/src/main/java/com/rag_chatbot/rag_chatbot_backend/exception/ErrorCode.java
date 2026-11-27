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
    public static final String MULTIPART_REQUEST_PARSED_FAILED = "MULTIPART_REQUEST_PARSED_FAILED";
    public static final String MAX_UPLOAD_SIZE_EXCEEDED = "MAX_UPLOAD_SIZE_EXCEEDED";
}

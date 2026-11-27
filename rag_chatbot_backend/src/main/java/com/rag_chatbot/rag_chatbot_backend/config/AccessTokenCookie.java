package com.rag_chatbot.rag_chatbot_backend.config;

import java.time.Duration;

import com.rag_chatbot.rag_chatbot_backend.service.auth.AccessTokenService;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AccessTokenCookie {
    public static final String NAME = "access_token";
    public static final boolean HTTP_ONLY = true;
    public static final boolean SECURE = true;
    public static final String SAME_SITE = "Strict";
    public static final String PATH = "/api";
    public static final Duration MAX_AGE = AccessTokenService.ACCESS_TOKEN_VALID_DURATION;
}

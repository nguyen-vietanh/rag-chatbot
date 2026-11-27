package com.rag_chatbot.rag_chatbot_backend.config;

import java.time.Duration;

import com.rag_chatbot.rag_chatbot_backend.service.auth.RefreshTokenService;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RefreshTokenCookie {
    public static final String NAME = "refresh_token";
    public static final boolean HTTP_ONLY = true;
    public static final boolean SECURE = true;
    public static final String SAME_SITE = "Strict";
    public static final String PATH = "/api/auth";
    public static final Duration MAX_AGE = RefreshTokenService.REFRESH_TOKEN_VALID_DURATION;
}

package com.rag_chatbot.rag_chatbot_backend.service.auth;

import java.time.Duration;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.rag_chatbot.rag_chatbot_backend.entity.RefreshToken;
import com.rag_chatbot.rag_chatbot_backend.repository.RefreshTokenRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RefreshTokenService {

    public static final Duration REFRESH_TOKEN_VALID_DURATION = Duration.ofDays(30);

    RefreshTokenRepository refreshTokenRepository;

    public RefreshToken save(RefreshToken refreshToken) {
        return this.refreshTokenRepository.save(refreshToken);
    }

    public Optional<RefreshToken> findByTokenRaw(String tokenRaw) {
        return this.refreshTokenRepository.findByTokenHash(TokenUtils.createTokenHash(tokenRaw));
    }
}

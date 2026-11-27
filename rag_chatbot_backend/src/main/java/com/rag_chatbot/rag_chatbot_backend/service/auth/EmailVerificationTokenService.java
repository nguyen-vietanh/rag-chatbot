package com.rag_chatbot.rag_chatbot_backend.service.auth;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.rag_chatbot.rag_chatbot_backend.entity.EmailVerificationToken;
import com.rag_chatbot.rag_chatbot_backend.repository.EmailVerificationTokenRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmailVerificationTokenService {

    EmailVerificationTokenRepository emailVerificationTokenRepository;

    public EmailVerificationToken save(EmailVerificationToken emailVerificationToken) {
        return this.emailVerificationTokenRepository.save(emailVerificationToken);
    }

    public Optional<EmailVerificationToken> findByTokenRaw(String tokenRaw) {
        return this.emailVerificationTokenRepository.findByTokenHash(TokenUtils.createTokenHash(tokenRaw));
    }

    public void delete(EmailVerificationToken emailVerificationToken) {
        this.emailVerificationTokenRepository.delete(emailVerificationToken);
    }
}

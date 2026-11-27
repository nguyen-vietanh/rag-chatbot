package com.rag_chatbot.rag_chatbot_backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rag_chatbot.rag_chatbot_backend.entity.EmailVerificationToken;


public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Long> {
    
    Optional<EmailVerificationToken> findByTokenHash(String tokenHash);
}

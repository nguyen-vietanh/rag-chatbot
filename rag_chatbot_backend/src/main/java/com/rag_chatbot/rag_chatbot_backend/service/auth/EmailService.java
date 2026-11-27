package com.rag_chatbot.rag_chatbot_backend.service.auth;

import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.rag_chatbot.rag_chatbot_backend.config.AppProperties;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmailService {

    JavaMailSender javaMailSender;
    AppProperties appProperties;

    public void sendVerificationEmail(String toEmail, String tokenRaw) {
        try {
            SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
            simpleMailMessage.setFrom("rag-chatbot@noreply.com");
            simpleMailMessage.setTo(toEmail);
            simpleMailMessage.setSubject("[RAG Chatbot] Verify your email");
            simpleMailMessage.setText("""
                %s/verify-email?token=%s
                expires in 24 hours
            """.formatted(this.appProperties.getFrontendUrl(), tokenRaw));
            this.javaMailSender.send(simpleMailMessage);
        } catch (MailException mailException) {
            log.warn("exception occurs while sending verification email to: {}", toEmail, mailException);
        }
    }
}

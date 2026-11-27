package com.rag_chatbot.rag_chatbot_backend.service.auth;

import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.password.CompromisedPasswordChecker;
import org.springframework.security.authentication.password.CompromisedPasswordDecision;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.password.HaveIBeenPwnedRestApiPasswordChecker;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.rag_chatbot.rag_chatbot_backend.dto.FieldErrorDetail;
import com.rag_chatbot.rag_chatbot_backend.dto.request.RegisterRequest;
import com.rag_chatbot.rag_chatbot_backend.dto.request.VerifyEmailRequest;
import com.rag_chatbot.rag_chatbot_backend.dto.response.UserResponse;
import com.rag_chatbot.rag_chatbot_backend.entity.EmailVerificationToken;
import com.rag_chatbot.rag_chatbot_backend.entity.User;
import com.rag_chatbot.rag_chatbot_backend.event.RegisterEvent;
import com.rag_chatbot.rag_chatbot_backend.exception.AppException;
import com.rag_chatbot.rag_chatbot_backend.exception.ErrorCode;
import com.rag_chatbot.rag_chatbot_backend.repository.UserRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RegisterService {

    Clock clock;
    UserRepository userRepository;
    PasswordEncoder passwordEncoder;
    ApplicationEventPublisher applicationEventPublisher;
    EmailVerificationTokenService emailVerificationTokenService;
    TransactionTemplate transactionTemplate;
    
    public UserResponse register(RegisterRequest registerRequest) {
        Optional<User> optionalUser = this.userRepository.findByEmail(registerRequest.getEmail().trim().toLowerCase());
        if (optionalUser.isPresent()) {
            throw AppException.fieldError(FieldErrorDetail.builder()
                .field("email")
                .code(ErrorCode.EMAIL_ALREADY_REGISTERED)
                .message("email already registered")
                .rejectedValue(registerRequest.getEmail())
                .build());
        }

        CompromisedPasswordChecker compromisedPasswordChecker = new HaveIBeenPwnedRestApiPasswordChecker();
        CompromisedPasswordDecision compromisedPasswordDecision = compromisedPasswordChecker.check(registerRequest.getPassword());
        if (compromisedPasswordDecision.isCompromised()) {
            throw AppException.fieldError(FieldErrorDetail.builder()
                .field("password")
                .code(ErrorCode.COMPROMISED_PASSWORD)
                .message("compromised password")
                .build());
        }

        User user = new User();
        user.setEmail(registerRequest.getEmail().trim().toLowerCase());
        user.setPasswordHash(this.passwordEncoder.encode(registerRequest.getPassword()));

        User savedUser = this.transactionTemplate.execute(transactionStatus -> this.saveUserWithEmailVerificationToken(user));

        return UserResponse.fromUser(savedUser);
    }

    private User saveUserWithEmailVerificationToken(User user) {
        User savedUser = this.userRepository.save(user);

        String emailVerificationTokenRaw = TokenUtils.createTokenRaw();
        EmailVerificationToken emailVerificationToken = new EmailVerificationToken();
        emailVerificationToken.setTokenHash(TokenUtils.createTokenHash(emailVerificationTokenRaw));
        emailVerificationToken.setExpiresAt(this.clock.instant().plus(24, ChronoUnit.HOURS));
        emailVerificationToken.setUser(savedUser);
        this.emailVerificationTokenService.save(emailVerificationToken);

        this.applicationEventPublisher.publishEvent(new RegisterEvent(savedUser.getEmail(), emailVerificationTokenRaw));

        return savedUser;
    }

    @Transactional
    public UserResponse verifyEmail(VerifyEmailRequest verifyEmailRequest) {
        EmailVerificationToken emailVerificationToken = this.emailVerificationTokenService
            .findByTokenRaw(verifyEmailRequest.getToken())
            .orElseThrow(() -> AppException.fieldError(FieldErrorDetail.builder()
                .field("token")
                .code(ErrorCode.EMAIL_VERIFICATION_TOKEN_NOT_FOUND)
                .message("email verification token not found")
                .rejectedValue(verifyEmailRequest.getToken())
                .build()));
        if (emailVerificationToken.getExpiresAt().isBefore(this.clock.instant())) {
            throw AppException.fieldError(FieldErrorDetail.builder()
                .field("token")
                .code(ErrorCode.EMAIL_VERIFICATION_TOKEN_EXPIRED)
                .message("email verification token expired")
                .rejectedValue(verifyEmailRequest.getToken())
                .build());
        }

        User user = emailVerificationToken.getUser();
        user.setEmailVerified(true);

        user = this.userRepository.save(user);
        this.emailVerificationTokenService.delete(emailVerificationToken);

        return UserResponse.fromUser(user);
    }
}

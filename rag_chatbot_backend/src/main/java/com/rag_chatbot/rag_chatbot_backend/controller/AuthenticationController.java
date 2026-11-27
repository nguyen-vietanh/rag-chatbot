package com.rag_chatbot.rag_chatbot_backend.controller;

import java.time.Clock;
import java.time.Duration;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rag_chatbot.rag_chatbot_backend.config.AccessTokenCookie;
import com.rag_chatbot.rag_chatbot_backend.config.RefreshTokenCookie;
import com.rag_chatbot.rag_chatbot_backend.dto.request.LoginRequest;
import com.rag_chatbot.rag_chatbot_backend.dto.response.LoginResponse;
import com.rag_chatbot.rag_chatbot_backend.dto.response.SuccessResponse;
import com.rag_chatbot.rag_chatbot_backend.dto.response.TokenResponse;
import com.rag_chatbot.rag_chatbot_backend.dto.response.UserResponse;
import com.rag_chatbot.rag_chatbot_backend.service.auth.AuthenticationService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationController {

    Clock clock;
    AuthenticationService authenticationService;

    @PostMapping(path = "/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse<UserResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {
        LoginResponse loginResult = this.authenticationService.login(loginRequest);
        TokenResponse tokenResponse = loginResult.getTokenResponse();
        ResponseCookie accessTokenCookie = this.createAccessTokenCookie(tokenResponse.getAccessToken(), AccessTokenCookie.MAX_AGE);
        ResponseCookie refreshTokenCookie = this.createRefreshTokenCookie(tokenResponse.getRefreshToken(), RefreshTokenCookie.MAX_AGE);
        return ResponseEntity.status(HttpStatus.OK)
            .header(HttpHeaders.SET_COOKIE, accessTokenCookie.toString())
            .header(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString())
            .body(SuccessResponse.<UserResponse>builder()
                .status(HttpStatus.OK.value())
                .message("login success")
                .data(loginResult.getUserResponse())
                .build());
    }

    @PostMapping(path = "/logout", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse<Void>> logout(@CookieValue(name = RefreshTokenCookie.NAME, required = false) String refreshToken) {
        this.authenticationService.logout(refreshToken);
        ResponseCookie accessTokenCookie = this.createAccessTokenCookie(null, Duration.ZERO);
        ResponseCookie refreshTokenCookie = this.createRefreshTokenCookie(null, Duration.ZERO);
        return ResponseEntity.status(HttpStatus.OK)
            .header(HttpHeaders.SET_COOKIE, accessTokenCookie.toString())
            .header(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString())
            .body(SuccessResponse.<Void>builder()
                .status(HttpStatus.OK.value())
                .message("logout success")
                .build());
    }

    @PostMapping(path = "/refresh", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse<Void>> refresh(@CookieValue(name = RefreshTokenCookie.NAME) @NotBlank String refreshToken) {
        TokenResponse tokenRefreshResponse = this.authenticationService.refresh(refreshToken);
        ResponseCookie accessTokenCookie = this.createAccessTokenCookie(tokenRefreshResponse.getAccessToken(), AccessTokenCookie.MAX_AGE);
        ResponseCookie refreshTokenCookie = this.createRefreshTokenCookie(
            tokenRefreshResponse.getRefreshToken(),
            Duration.between(this.clock.instant(), tokenRefreshResponse.getRefreshTokenExpiresAt()));
        return ResponseEntity.status(HttpStatus.OK)
            .header(HttpHeaders.SET_COOKIE, accessTokenCookie.toString())
            .header(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString())
            .body(SuccessResponse.<Void>builder()
                .status(HttpStatus.OK.value())
                .message("token refresh success")
                .build());
    }

    @GetMapping(path = "/csrf")
    public ResponseEntity<Void> csrf() {
        return ResponseEntity.noContent().build();
    }

    @GetMapping(path = "/me", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse<UserResponse>> me() {
        UserResponse meResponse = this.authenticationService.me();
        return ResponseEntity.status(HttpStatus.OK)
            .body(SuccessResponse.<UserResponse>builder()
                .status(HttpStatus.OK.value())
                .message("get authenticated user success")
                .data(meResponse)
                .build());
    }

    private ResponseCookie createAccessTokenCookie(String accessToken, Duration maxAge) {
        return ResponseCookie.from(AccessTokenCookie.NAME, accessToken)
            .httpOnly(AccessTokenCookie.HTTP_ONLY)
            .sameSite(AccessTokenCookie.SAME_SITE)
            .secure(AccessTokenCookie.SECURE)
            .path(AccessTokenCookie.PATH)
            .maxAge(maxAge)
            .build();
    }

    private ResponseCookie createRefreshTokenCookie(String refreshToken, Duration maxAge) {
        return ResponseCookie.from(RefreshTokenCookie.NAME, refreshToken)
            .httpOnly(RefreshTokenCookie.HTTP_ONLY)
            .sameSite(RefreshTokenCookie.SAME_SITE)
            .secure(RefreshTokenCookie.SECURE)
            .path(RefreshTokenCookie.PATH)
            .maxAge(maxAge)
            .build();
    }
}

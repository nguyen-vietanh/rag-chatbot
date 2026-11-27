package com.rag_chatbot.rag_chatbot_backend.service.auth;

import java.time.Clock;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rag_chatbot.rag_chatbot_backend.constant.Authority;
import com.rag_chatbot.rag_chatbot_backend.dto.request.LoginRequest;
import com.rag_chatbot.rag_chatbot_backend.dto.response.LoginResponse;
import com.rag_chatbot.rag_chatbot_backend.dto.response.TokenResponse;
import com.rag_chatbot.rag_chatbot_backend.dto.response.UserResponse;
import com.rag_chatbot.rag_chatbot_backend.entity.RefreshToken;
import com.rag_chatbot.rag_chatbot_backend.entity.User;
import com.rag_chatbot.rag_chatbot_backend.exception.AppException;
import com.rag_chatbot.rag_chatbot_backend.exception.ErrorCode;
import com.rag_chatbot.rag_chatbot_backend.service.user.UserDetailsImpl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationService {

    Clock clock;
    AuthenticationManager authenticationManager;
    AccessTokenService accessTokenService;
    RefreshTokenService refreshTokenService;

    public LoginResponse login(LoginRequest loginRequest) {
        Authentication authentication = UsernamePasswordAuthenticationToken
            .unauthenticated(loginRequest.getEmail(), loginRequest.getPassword());
        authentication = this.authenticationManager.authenticate(authentication);

        UserDetailsImpl userDetailsImpl = (UserDetailsImpl) authentication.getPrincipal();
        Long userId = userDetailsImpl.getUserId();
        String userEmail = userDetailsImpl.getUsername();
        Set<String> authorities = userDetailsImpl.getAuthorities().stream()
            .map(grantedAuthority -> grantedAuthority.getAuthority())
            .collect(Collectors.toUnmodifiableSet());

        UserResponse loginResponse = UserResponse.builder()
            .id(userId)
            .email(userEmail)
            .emailVerified(userDetailsImpl.isEnabled())
            .authorities(authorities)
            .build();

        TokenResponse tokenResponse = new TokenResponse();
        String accessToken = this.accessTokenService.createAccessToken(userEmail, userId, authorities);
        tokenResponse.setAccessToken(accessToken);

        String refreshTokenRaw = TokenUtils.createTokenRaw();
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setTokenHash(TokenUtils.createTokenHash(refreshTokenRaw));
        refreshToken.setExpiresAt(this.clock.instant().plus(RefreshTokenService.REFRESH_TOKEN_VALID_DURATION));
        refreshToken.setUser(userDetailsImpl.getUser());
        this.refreshTokenService.save(refreshToken);
        tokenResponse.setRefreshToken(refreshTokenRaw);

        return new LoginResponse(loginResponse, tokenResponse);
    }

    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken == null) {
            return;
        }

        this.refreshTokenService.findByTokenRaw(refreshToken)
            .filter(rt -> rt.getRevokedAt() == null)
            .ifPresent(rt -> rt.setRevokedAt(this.clock.instant()));
    }

    @Transactional
    public TokenResponse refresh(String refreshToken) {
        RefreshToken rt = this.refreshTokenService.findByTokenRaw(refreshToken)
            .orElseThrow(() -> AppException.badRequest(ErrorCode.REFRESH_TOKEN_NOT_FOUND, "refresh token not found"));
        if (rt.getRevokedAt() != null) {
            throw AppException.badRequest(ErrorCode.REFRESH_TOKEN_ALREADY_REVOKED, "refresh token already revoked");
        }

        if (rt.getExpiresAt().isBefore(this.clock.instant())) {
            throw AppException.badRequest(ErrorCode.REFRESH_TOKEN_EXPIRED, "refresh token expired");
        }

        rt.setRevokedAt(this.clock.instant());
        rt = this.refreshTokenService.save(rt);

        User user = rt.getUser();
        String newAccessToken = this.accessTokenService.createAccessToken(user.getEmail(), user.getId(), Set.of(Authority.ROLE_USER));

        String newRefreshTokenRaw = TokenUtils.createTokenRaw();
        RefreshToken newRefreshToken = new RefreshToken();
        newRefreshToken.setTokenHash(TokenUtils.createTokenHash(newRefreshTokenRaw));
        newRefreshToken.setExpiresAt(rt.getExpiresAt());
        newRefreshToken.setUser(user);
        newRefreshToken = this.refreshTokenService.save(newRefreshToken);

        TokenResponse tokenRefreshResponse = new TokenResponse();
        tokenRefreshResponse.setAccessToken(newAccessToken);
        tokenRefreshResponse.setRefreshToken(newRefreshTokenRaw);
        tokenRefreshResponse.setRefreshTokenExpiresAt(newRefreshToken.getExpiresAt());

        return tokenRefreshResponse;
    }

    public UserResponse me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Jwt jwt = (Jwt) authentication.getPrincipal();
        return UserResponse.builder()
            .id(jwt.getClaim("id"))
            .email(jwt.getSubject())
            .emailVerified(true)
            .authorities(authentication.getAuthorities().stream()
                .map(grantedAuthority -> grantedAuthority.getAuthority())
                .collect(Collectors.toUnmodifiableSet()))
            .build();
    }
}

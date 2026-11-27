package com.rag_chatbot.rag_chatbot_backend.service.auth;

import java.time.Clock;
import java.time.Duration;
import java.util.Set;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AccessTokenService {

    public static final Duration ACCESS_TOKEN_VALID_DURATION = Duration.ofMinutes(15);
    
    Clock clock;
    JwtEncoder jwtEncoder;

    public String createAccessToken(String email, Long id, Set<String> authorities) {
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .subject(email)
            .claim("id", id)
            .expiresAt(this.clock.instant().plus(ACCESS_TOKEN_VALID_DURATION))
            .claim("authorities", authorities)
            .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}

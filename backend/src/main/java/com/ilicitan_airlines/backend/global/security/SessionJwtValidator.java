package com.ilicitan_airlines.backend.global.security;

import com.ilicitan_airlines.backend.identify.enums.UserAccountStatus;
import com.ilicitan_airlines.backend.identify.repository.AuthSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SessionJwtValidator implements OAuth2TokenValidator<Jwt> {
    private static final OAuth2Error INVALID_SESSION = new OAuth2Error("invalid_token", "Sesión inválida o revocada", null);
    private final AuthSessionRepository authSessionRepository;

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        String sessionId = token.getClaimAsString("sid");
        String role = token.getClaimAsString("role");
        if (sessionId == null || role == null || token.getSubject() == null || token.getExpiresAt() == null) {
            return OAuth2TokenValidatorResult.failure(INVALID_SESSION);
        }
        UUID familyId;
        Long userId;
        try {
            familyId = UUID.fromString(sessionId);
            userId = Long.valueOf(token.getSubject());
        } catch (IllegalArgumentException e) {
            return OAuth2TokenValidatorResult.failure(INVALID_SESSION);
        }
        return authSessionRepository.existsActiveSession(familyId, userId, UserAccountStatus.ACTIVE, role, LocalDateTime.now(ZoneOffset.UTC))
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(INVALID_SESSION);
    }
}
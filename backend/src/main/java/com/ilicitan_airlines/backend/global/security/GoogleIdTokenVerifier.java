package com.ilicitan_airlines.backend.global.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Component
public class GoogleIdTokenVerifier {
    private final JwtDecoder decoder;

    public GoogleIdTokenVerifier(@Value("${auth.google.client-id}") String clientId) {
        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder
                .withJwkSetUri("https://www.googleapis.com/oauth2/v3/certs")
                .jwsAlgorithm(SignatureAlgorithm.RS256)
                .build();

        jwtDecoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefault(),
                new JwtAudienceValidator(clientId),
                new JwtClaimValidator<String>("iss", issuer ->
                        "https://accounts.google.com".equals(issuer) || "accounts.google.com".equals(issuer))
        ));

        this.decoder = jwtDecoder;
    }

    public Jwt verify(String idToken) {
        try {
            Jwt jwt = decoder.decode(idToken);

            if (jwt.getExpiresAt() == null ||
                    !StringUtils.hasText(jwt.getSubject()) ||
                    !StringUtils.hasText(jwt.getClaimAsString("email")) ||
                    !Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified")) ||
                    !StringUtils.hasText(jwt.getClaimAsString("nonce"))) {
                throw invalidToken();
            }

            return jwt;
        } catch (JwtException e) {
            throw invalidToken();
        }
    }

    private ResponseStatusException invalidToken() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token de Google inválido");
    }
}
package com.ilicitan_airlines.backend.identify.service;

import com.ilicitan_airlines.backend.identify.dto.user.response.OAuthChallengeResponse;
import com.ilicitan_airlines.backend.identify.entity.AuthOAuthChallenge;
import com.ilicitan_airlines.backend.identify.enums.AuthAccountProvider;
import com.ilicitan_airlines.backend.identify.enums.AuthSessionClientType;
import com.ilicitan_airlines.backend.identify.repository.AuthOAuthChallengeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
public class AuthOAuthChallengeService {
    private final AuthOAuthChallengeRepository authOAuthChallengeRepository;
    private final TokenService tokenService;

    @Value("${auth.oauth-challenge.expiration-seconds}")
    private long expirationSeconds;

    @Transactional
    public OAuthChallengeResponse createChallenge(AuthAccountProvider provider, AuthSessionClientType clientType) {
        String nonce = tokenService.generateOpaqueToken();

        authOAuthChallengeRepository.save(
                AuthOAuthChallenge.builder()
                        .nonceHash(tokenService.hashOpaqueToken(nonce))
                        .provider(provider)
                        .clientType(clientType)
                        .expiresAt(LocalDateTime.now(ZoneOffset.UTC).plusSeconds(expirationSeconds))
                        .build()
        );

        return new OAuthChallengeResponse(nonce, expirationSeconds);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void consume(String nonce, AuthAccountProvider provider, AuthSessionClientType clientType) {
        if (nonce == null || !nonce.matches("^[A-Za-z0-9_-]{43}$")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Nonce inválido");
        }

        if (authOAuthChallengeRepository.consume(
                tokenService.hashOpaqueToken(nonce),
                provider,
                clientType,
                LocalDateTime.now(ZoneOffset.UTC)
        ) != 1) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Nonce inválido o expirado");
        }
    }
}
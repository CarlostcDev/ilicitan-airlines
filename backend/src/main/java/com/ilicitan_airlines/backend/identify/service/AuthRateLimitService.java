package com.ilicitan_airlines.backend.identify.service;

import com.ilicitan_airlines.backend.identify.enums.AuthRateLimitScope;
import com.ilicitan_airlines.backend.identify.repository.AuthRateLimitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
public class AuthRateLimitService {
    private final AuthRateLimitRepository authRateLimitRepository;
    private final TokenService tokenService;

    @Transactional
    public boolean tryAcquire(AuthRateLimitScope scope, String subject, int limit, Duration window) {
        long seconds = window.toSeconds();
        long epoch = Instant.now().getEpochSecond();
        LocalDateTime windowStart = LocalDateTime.ofEpochSecond(
                epoch - Math.floorMod(epoch, seconds), 0, ZoneOffset.UTC
        );

        return authRateLimitRepository.increment(
                scope,
                tokenService.hashOpaqueToken(subject),
                windowStart,
                windowStart.plusSeconds(seconds),
                limit
        ) <= limit;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean tryAcquireIndependent(AuthRateLimitScope scope, String subject, int limit, Duration window) {
        return tryAcquire(scope, subject, limit, window);
    }
}
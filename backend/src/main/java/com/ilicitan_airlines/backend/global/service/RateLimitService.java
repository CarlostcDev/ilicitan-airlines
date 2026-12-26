package com.ilicitan_airlines.backend.global.service;

import com.ilicitan_airlines.backend.global.enums.RateLimitScope;
import com.ilicitan_airlines.backend.global.repository.RateLimitRepository;
import com.ilicitan_airlines.backend.identify.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
public class RateLimitService {
    private final RateLimitRepository rateLimitRepository;
    private final TokenService tokenService;

    @Transactional
    public boolean tryAcquire(RateLimitScope scope, String subject, int limit, Duration window) {
        long seconds = window.toSeconds();
        long epoch = Instant.now().getEpochSecond();
        LocalDateTime windowStart = LocalDateTime.ofEpochSecond(
                epoch - Math.floorMod(epoch, seconds), 0, ZoneOffset.UTC
        );

        return rateLimitRepository.increment(
                scope,
                tokenService.hashOpaqueToken(subject),
                windowStart,
                windowStart.plusSeconds(seconds),
                limit
        ) <= limit;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean tryAcquireIndependent(RateLimitScope scope, String subject, int limit, Duration window) {
        return tryAcquire(scope, subject, limit, window);
    }

    @Scheduled(cron = "0 0 * * * *", zone = "UTC")
    @Transactional
    public void cleanup() {
        rateLimitRepository.deleteExpired(LocalDateTime.now(ZoneOffset.UTC));
    }
}
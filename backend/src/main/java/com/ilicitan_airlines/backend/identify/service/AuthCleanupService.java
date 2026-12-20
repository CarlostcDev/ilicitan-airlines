package com.ilicitan_airlines.backend.identify.service;

import com.ilicitan_airlines.backend.identify.repository.AuthEmailVerificationRepository;
import com.ilicitan_airlines.backend.identify.repository.AuthOAuthChallengeRepository;
import com.ilicitan_airlines.backend.identify.repository.AuthPasswordResetRepository;
import com.ilicitan_airlines.backend.identify.repository.AuthRateLimitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
public class AuthCleanupService {
    private final AuthEmailVerificationRepository authEmailVerificationRepository;
    private final AuthRateLimitRepository authRateLimitRepository;
    private final AuthPasswordResetRepository authPasswordResetRepository;
    private final AuthOAuthChallengeRepository authOAuthChallengeRepository;

    @Scheduled(cron = "0 0 * * * *", zone = "UTC")
    @Transactional
    public void cleanup() {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        authEmailVerificationRepository.deleteExpired(now);
        authPasswordResetRepository.deleteExpired(now);
        authOAuthChallengeRepository.deleteExpired(now);
        authRateLimitRepository.deleteExpired(now);
    }
}
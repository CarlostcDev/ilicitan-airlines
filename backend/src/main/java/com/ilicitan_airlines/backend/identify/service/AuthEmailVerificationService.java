package com.ilicitan_airlines.backend.identify.service;

import com.ilicitan_airlines.backend.global.enums.RateLimitScope;
import com.ilicitan_airlines.backend.global.service.MailService;
import com.ilicitan_airlines.backend.global.service.RateLimitService;
import com.ilicitan_airlines.backend.identify.dto.user.request.EmailVerificationRequest;
import com.ilicitan_airlines.backend.identify.entity.AuthEmailVerification;
import com.ilicitan_airlines.backend.identify.repository.AuthEmailVerificationRepository;
import com.ilicitan_airlines.backend.identify.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

import java.security.MessageDigest;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthEmailVerificationService {
    private final AuthEmailVerificationRepository authEmailVerificationRepository;
    private final UserAccountRepository userAccountRepository;
    private final TokenService tokenService;
    private final MailService mailService;
    private final ApplicationEventPublisher eventPublisher;
    private final RateLimitService authRateLimitService;

    @Value("${auth.email-verification.expiration-minutes}")
    private long expirationMinutes;

    @Value("${auth.email-verification.resend-seconds}")
    private long resendSeconds;

    @Value("${auth.email-verification.max-per-email-per-day}")
    private int maxPerEmailPerDay;

    @Value("${auth.email-verification.max-attempts}")
    private int maxAttempts;

    @Value("${auth.mail.max-global-per-day}")
    private int maxGlobalPerDay;

    @Transactional
    public void requestVerification(EmailVerificationRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userAccountRepository.existsByEmailIgnoreCase(email)) return;

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        AuthEmailVerification verification = authEmailVerificationRepository.findByEmailIgnoreCase(email).orElse(null);

        if (verification != null && verification.getSentAt().plusSeconds(resendSeconds).isAfter(now)) return;
        if (!authRateLimitService.tryAcquire(RateLimitScope.EMAIL_VERIFICATION_EMAIL, email, maxPerEmailPerDay, Duration.ofDays(1))) return;
        if (!authRateLimitService.tryAcquire(RateLimitScope.AUTH_EMAIL_GLOBAL, "GLOBAL", maxGlobalPerDay, Duration.ofDays(1))) return;

        String code;
        byte[] codeHash;

        do {
            code = tokenService.generateVerificationCode();
            codeHash = tokenService.hashEmailVerificationCode(email, code);
        } while (verification != null && MessageDigest.isEqual(verification.getCodeHash(), codeHash));

        LocalDateTime expiresAt = now.plusMinutes(expirationMinutes);

        if (verification == null) {
            authEmailVerificationRepository.save(
                    AuthEmailVerification.builder()
                            .email(email)
                            .codeHash(codeHash)
                            .sentAt(now)
                            .expiresAt(expiresAt)
                            .build()
            );
        } else {
            verification.renew(codeHash, now, expiresAt);
        }

        eventPublisher.publishEvent(new EmailVerificationEvent(email, code));
    }

    @Async("mailExecutor")
    @TransactionalEventListener
    public void sendVerificationEmail(EmailVerificationEvent event) {
        String body = """
                Bienvenido a Ilicitan Airlines.

                Tu código de verificación es:

                %s

                Este código caducará en %d minutos.

                Si no has solicitado crear una cuenta, ignora este mensaje.

                Ilicitan Airlines
                """.formatted(event.code(), expirationMinutes);

        try {
            mailService.send(event.email(), "Verifica tu correo electrónico", body);
        } catch (MailException e) {
            log.warn("No se pudo enviar el correo de verificación: {}", e.getClass().getSimpleName());
        }
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public boolean consume(String email, String code, LocalDateTime now) {
        AuthEmailVerification verification = authEmailVerificationRepository.findByEmailIgnoreCase(email).orElse(null);

        if (verification == null || !verification.isActive(now, maxAttempts)) return false;

        byte[] codeHash = tokenService.hashEmailVerificationCode(verification.getEmail(), code);

        if (!MessageDigest.isEqual(verification.getCodeHash(), codeHash)) {
            verification.registerFailure();
            return false;
        }

        verification.consume(now, maxAttempts);
        return true;
    }

    public record EmailVerificationEvent(String email, String code) {}
}
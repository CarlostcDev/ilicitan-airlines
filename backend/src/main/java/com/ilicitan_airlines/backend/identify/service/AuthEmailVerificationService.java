package com.ilicitan_airlines.backend.identify.service;

import com.ilicitan_airlines.backend.global.service.MailService;
import com.ilicitan_airlines.backend.identify.dto.user.request.EmailVerificationRequest;
import com.ilicitan_airlines.backend.identify.entity.AuthEmailVerification;
import com.ilicitan_airlines.backend.identify.enums.AuthRateLimitScope;
import com.ilicitan_airlines.backend.identify.repository.AuthEmailVerificationRepository;
import com.ilicitan_airlines.backend.identify.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.server.ResponseStatusException;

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
    private final AuthRateLimitService authRateLimitService;

    @Value("${auth.email-verification.expiration-minutes}")
    private long expirationMinutes;

    @Value("${auth.email-verification.resend-seconds}")
    private long resendSeconds;

    @Value("${auth.email-verification.url}")
    private String verificationUrl;

    @Value("${auth.email-verification.max-per-email-per-day}")
    private int maxPerEmailPerDay;

    @Value("${auth.mail.max-global-per-day}")
    private int maxGlobalPerDay;

    @Transactional
    public void requestVerification(EmailVerificationRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userAccountRepository.existsByEmailIgnoreCase(email)) return;
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        AuthEmailVerification verification = authEmailVerificationRepository.findByEmailIgnoreCase(email).orElse(null);
        if (verification != null && verification.getUpdatedAt().plusSeconds(resendSeconds).isAfter(now)) return;
        if (!authRateLimitService.tryAcquire(AuthRateLimitScope.EMAIL_VERIFICATION_EMAIL, email, maxPerEmailPerDay, Duration.ofDays(1))) return;
        if (!authRateLimitService.tryAcquire(AuthRateLimitScope.AUTH_EMAIL_GLOBAL, "GLOBAL", maxGlobalPerDay, Duration.ofDays(1))) return;
        String token = tokenService.generateOpaqueToken();
        byte[] tokenHash = tokenService.hashOpaqueToken(token);
        LocalDateTime expiresAt = now.plusMinutes(expirationMinutes);
        if (verification == null) {
            authEmailVerificationRepository.save(AuthEmailVerification.builder().email(email).tokenHash(tokenHash).expiresAt(expiresAt).build());
        } else {
            verification.renew(tokenHash, expiresAt);
        }
        eventPublisher.publishEvent(new EmailVerificationEvent(email, token));
    }

    @Async("mailExecutor")
    @TransactionalEventListener
    public void sendVerificationEmail(EmailVerificationEvent event) {
        String body = """
                Bienvenido a Ilicitan Airlines.

                Para completar el registro de tu cuenta, accede al siguiente enlace:

                %s#token=%s

                Este enlace caducará en %d minutos.

                Si no has solicitado crear una cuenta, ignora este mensaje.

                Ilicitan Airlines
                """.formatted(verificationUrl, event.token(), expirationMinutes);
        try {
            mailService.send(event.email(), "Verifica tu correo electrónico", body);
        } catch (MailException e) {
            log.warn("No se pudo enviar el correo de verificación: {}", e.getClass().getSimpleName());
        }
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public String consume(String token, LocalDateTime now) {
        AuthEmailVerification verification = authEmailVerificationRepository
                .findByTokenHash(tokenService.hashOpaqueToken(token))
                .filter(value -> value.isActive(now))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token de verificación inválido o expirado"));
        verification.consume(now);
        return verification.getEmail();
    }

    public record EmailVerificationEvent(String email, String token) {}
}
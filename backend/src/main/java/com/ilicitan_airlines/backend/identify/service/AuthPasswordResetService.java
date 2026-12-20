package com.ilicitan_airlines.backend.identify.service;

import com.ilicitan_airlines.backend.global.service.MailService;
import com.ilicitan_airlines.backend.identify.dto.user.request.PasswordResetRequest;
import com.ilicitan_airlines.backend.identify.dto.user.request.PasswordResetConfirmRequest;
import com.ilicitan_airlines.backend.identify.entity.*;
import com.ilicitan_airlines.backend.identify.enums.*;
import com.ilicitan_airlines.backend.identify.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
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
public class AuthPasswordResetService {
    private final AuthPasswordResetRepository authPasswordResetRepository;
    private final UserAccountRepository userAccountRepository;
    private final AuthAccountRepository authAccountRepository;
    private final AuthSessionRepository authSessionRepository;
    private final AuthRateLimitService authRateLimitService;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;
    private final ApplicationEventPublisher eventPublisher;

    @Value("${auth.password-reset.expiration-minutes}")
    private long expirationMinutes;

    @Value("${auth.password-reset.resend-seconds}")
    private long resendSeconds;

    @Value("${auth.password-reset.url}")
    private String resetUrl;

    @Value("${auth.password-reset.max-per-email-per-day}")
    private int maxPerEmailPerDay;

    @Value("${auth.mail.max-global-per-day}")
    private int maxGlobalPerDay;

    @Transactional
    public void requestReset(PasswordResetRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        UserAccount userAccount = userAccountRepository.findByEmailIgnoreCase(email).orElse(null);
        if (userAccount == null || userAccount.getStatus() != UserAccountStatus.ACTIVE || userAccount.getEmailVerifiedAt() == null) return;
        if (authAccountRepository.findByUserAccount_IdAndProvider(userAccount.getId(), AuthAccountProvider.EMAIL).isEmpty()) return;
        AuthPasswordReset reset = authPasswordResetRepository.findByUserAccount_Id(userAccount.getId()).orElse(null);
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        if (reset != null && reset.getUpdatedAt().plusSeconds(resendSeconds).isAfter(now)) return;
        if (!authRateLimitService.tryAcquire(AuthRateLimitScope.PASSWORD_RESET_EMAIL, email, maxPerEmailPerDay, Duration.ofDays(1))) return;
        if (!authRateLimitService.tryAcquire(AuthRateLimitScope.AUTH_EMAIL_GLOBAL, "GLOBAL", maxGlobalPerDay, Duration.ofDays(1))) return;
        String token = tokenService.generateOpaqueToken();
        byte[] tokenHash = tokenService.hashOpaqueToken(token);
        LocalDateTime expiresAt = now.plusMinutes(expirationMinutes);
        if (reset == null) {
            authPasswordResetRepository.save(
                AuthPasswordReset.builder()
                    .userAccount(userAccount)
                    .tokenHash(tokenHash)
                    .expiresAt(expiresAt)
                    .build()
            );
        } else {
            reset.renew(tokenHash, expiresAt);
        }
        eventPublisher.publishEvent(new PasswordResetEvent(email, token));
    }

    @Transactional
    public void confirmReset(PasswordResetConfirmRequest request) {
        byte[] hash = tokenService.hashOpaqueToken(request.token());
        UserAccount userAccount = authPasswordResetRepository.findUserIdByTokenHash(hash)
            .flatMap(userAccountRepository::findByIdForUpdate)
            .orElseThrow(this::invalidToken);

        if (userAccount.getStatus() != UserAccountStatus.ACTIVE || userAccount.getEmailVerifiedAt() == null) {
            throw invalidToken();
        }
        AuthPasswordReset reset = authPasswordResetRepository.findByTokenHash(hash).orElseThrow(this::invalidToken);
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        if (!reset.isActive(now)) throw invalidToken();
        AuthAccount authAccount = authAccountRepository
            .findByUserAccount_IdAndProvider(userAccount.getId(), AuthAccountProvider.EMAIL)
            .orElseThrow(this::invalidToken);
        authAccount.updatePasswordHash(passwordEncoder.encode(request.newPassword()));
        reset.consume(now);
        authSessionRepository.findAllByUserAccount_IdAndRevokedAtIsNull(userAccount.getId())
                .stream()
                .filter(session -> session.isActive(now))
                .forEach(session -> session.revoke(now, AuthSessionRevocationReason.PASSWORD_CHANGED));
        eventPublisher.publishEvent(new PasswordChangedEvent(userAccount.getEmail()));
    }

    @Async("mailExecutor")
    @TransactionalEventListener
    public void sendResetEmail(PasswordResetEvent event) {
        String body = """
                Hemos recibido una solicitud para recuperar la contraseña de tu cuenta de Ilicitan Airlines.

                Para establecer una nueva contraseña, accede al siguiente enlace:

                %s#token=%s

                Este enlace caducará en %d minutos.

                Si no has solicitado este cambio, ignora este mensaje.

                Ilicitan Airlines
                """.formatted(resetUrl, event.token(), expirationMinutes);
        try {
            mailService.send(event.email(), "Recuperación de contraseña", body);
        } catch (MailException e) {
            log.warn("No se pudo enviar el correo de recuperación: {}", e.getClass().getSimpleName());
        }
    }

    @Async("mailExecutor")
    @TransactionalEventListener
    public void sendPasswordChangedEmail(PasswordChangedEvent event) {
        try {
            mailService.send(event.email(), "Contraseña actualizada", """
                    La contraseña de tu cuenta de Ilicitan Airlines ha sido actualizada correctamente.

                    Si no reconoces este cambio, contacta con nuestro servicio de atención al cliente.

                    Ilicitan Airlines
                    """);
        } catch (MailException e) {
            log.warn("No se pudo enviar la notificación de seguridad: {}", e.getClass().getSimpleName());
        }
    }

    private ResponseStatusException invalidToken() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token de recuperación inválido o expirado");
    }

    public record PasswordResetEvent(String email, String token) {}
    public record PasswordChangedEvent(String email) {}
}
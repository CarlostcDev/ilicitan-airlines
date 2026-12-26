package com.ilicitan_airlines.backend.identify.service;

import com.ilicitan_airlines.backend.global.enums.RateLimitScope;
import com.ilicitan_airlines.backend.global.service.MailService;
import com.ilicitan_airlines.backend.global.service.RateLimitService;
import com.ilicitan_airlines.backend.identify.dto.user.request.PasswordResetConfirmRequest;
import com.ilicitan_airlines.backend.identify.dto.user.request.PasswordResetRequest;
import com.ilicitan_airlines.backend.identify.entity.AuthAccount;
import com.ilicitan_airlines.backend.identify.entity.AuthPasswordReset;
import com.ilicitan_airlines.backend.identify.entity.UserAccount;
import com.ilicitan_airlines.backend.identify.enums.AuthAccountProvider;
import com.ilicitan_airlines.backend.identify.enums.UserAccountStatus;
import com.ilicitan_airlines.backend.identify.repository.AuthAccountRepository;
import com.ilicitan_airlines.backend.identify.repository.AuthPasswordResetRepository;
import com.ilicitan_airlines.backend.identify.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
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
public class AuthPasswordResetService {
    private final AuthPasswordResetRepository authPasswordResetRepository;
    private final UserAccountRepository userAccountRepository;
    private final AuthAccountRepository authAccountRepository;
    private final RateLimitService authRateLimitService;
    private final AuthPasswordService authPasswordService;
    private final TokenService tokenService;
    private final MailService mailService;
    private final ApplicationEventPublisher eventPublisher;

    @Value("${auth.password-reset.expiration-minutes}")
    private long expirationMinutes;

    @Value("${auth.password-reset.resend-seconds}")
    private long resendSeconds;

    @Value("${auth.password-reset.max-attempts}")
    private int maxAttempts;

    @Value("${auth.password-reset.max-per-email-per-day}")
    private int maxPerEmailPerDay;

    @Value("${auth.mail.max-global-per-day}")
    private int maxGlobalPerDay;

    @Transactional
    public void requestReset(PasswordResetRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        UserAccount userAccount = userAccountRepository.findByEmailIgnoreCase(email).orElse(null);
        if (userAccount == null || userAccount.getStatus() != UserAccountStatus.ACTIVE || userAccount.getEmailVerifiedAt() == null) return;
        if (!authAccountRepository.existsByUserAccount_IdAndProvider(userAccount.getId(), AuthAccountProvider.EMAIL)) return;

        AuthPasswordReset reset = authPasswordResetRepository.findByUserAccount_Id(userAccount.getId()).orElse(null);
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        if (reset != null && reset.getSentAt().plusSeconds(resendSeconds).isAfter(now)) return;
        if (!authRateLimitService.tryAcquire(RateLimitScope.PASSWORD_RESET_EMAIL, email, maxPerEmailPerDay, Duration.ofDays(1))) return;
        if (!authRateLimitService.tryAcquire(RateLimitScope.AUTH_EMAIL_GLOBAL, "GLOBAL", maxGlobalPerDay, Duration.ofDays(1))) return;

        String code;
        byte[] codeHash;

        do {
            code = tokenService.generateVerificationCode();
            codeHash = tokenService.hashPasswordResetCode(userAccount.getId(), code);
        } while (reset != null && MessageDigest.isEqual(reset.getCodeHash(), codeHash));

        LocalDateTime expiresAt = now.plusMinutes(expirationMinutes);

        if (reset == null) {
            authPasswordResetRepository.save(
                    AuthPasswordReset.builder()
                            .userAccount(userAccount)
                            .codeHash(codeHash)
                            .sentAt(now)
                            .expiresAt(expiresAt)
                            .build()
            );
        } else {
            reset.renew(codeHash, now, expiresAt);
        }

        eventPublisher.publishEvent(new PasswordResetEvent(email, code));
    }

    @Transactional
    public boolean confirmReset(PasswordResetConfirmRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        UserAccount userAccount = userAccountRepository.findByEmailIgnoreCase(email).orElse(null);
        if (userAccount == null || userAccount.getStatus() != UserAccountStatus.ACTIVE || userAccount.getEmailVerifiedAt() == null) return false;

        AuthPasswordReset reset = authPasswordResetRepository.findByUserAccount_Id(userAccount.getId()).orElse(null);
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        if (reset == null || !reset.isActive(now, maxAttempts)) return false;

        byte[] codeHash = tokenService.hashPasswordResetCode(userAccount.getId(), request.verificationCode());

        if (!MessageDigest.isEqual(reset.getCodeHash(), codeHash)) {
            reset.registerFailure();
            return false;
        }

        AuthAccount authAccount = authAccountRepository
                .findByUserAccount_IdAndProvider(userAccount.getId(), AuthAccountProvider.EMAIL)
                .orElse(null);

        if (authAccount == null) return false;

        reset.consume(now, maxAttempts);
        authPasswordService.replacePassword(authAccount, request.newPassword(), now);
        return true;
    }

    @Async("mailExecutor")
    @TransactionalEventListener
    public void sendResetEmail(PasswordResetEvent event) {
        String body = """
                Hemos recibido una solicitud para recuperar la contraseña de tu cuenta de Ilicitan Airlines.

                Tu código de verificación es:

                %s

                Este código caducará en %d minutos.

                Si no has solicitado este cambio, ignora este mensaje.

                Ilicitan Airlines
                """.formatted(event.code(), expirationMinutes);

        try {
            mailService.send(event.email(), "Recuperación de contraseña", body);
        } catch (MailException e) {
            log.warn("No se pudo enviar el correo de recuperación: {}", e.getClass().getSimpleName());
        }
    }

    public record PasswordResetEvent(String email, String code) {}
}
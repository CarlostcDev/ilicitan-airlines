package com.ilicitan_airlines.backend.identify.service;

import com.ilicitan_airlines.backend.global.security.GoogleIdTokenVerifier;
import com.ilicitan_airlines.backend.global.service.MailService;
import com.ilicitan_airlines.backend.identify.dto.user.request.ChangePasswordRequest;
import com.ilicitan_airlines.backend.identify.dto.user.request.SetPasswordRequest;
import com.ilicitan_airlines.backend.identify.entity.AuthAccount;
import com.ilicitan_airlines.backend.identify.entity.UserAccount;
import com.ilicitan_airlines.backend.identify.enums.*;
import com.ilicitan_airlines.backend.identify.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthPasswordService {
    private final UserAccountRepository userAccountRepository;
    private final AuthAccountRepository authAccountRepository;
    private final AuthSessionRepository authSessionRepository;
    private final AuthPasswordResetRepository authPasswordResetRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;
    private final ApplicationEventPublisher eventPublisher;
    private final GoogleIdTokenVerifier googleIdTokenVerifier;
    private final AuthOAuthChallengeService authOAuthChallengeService;

    @Transactional
    public void changePassword(Long userId, UUID familyId, String role, ChangePasswordRequest request) {
        UserAccount userAccount = requireAuthenticatedUser(userId, familyId, role);
        AuthAccount authAccount = authAccountRepository
                .findByUserAccount_IdAndProvider(userAccount.getId(), AuthAccountProvider.EMAIL)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "La cuenta no dispone de contraseña local"));
        if (!passwordEncoder.matches(request.currentPassword(), authAccount.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Contraseña actual incorrecta");
        }
        if (request.currentPassword().equals(request.newPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La nueva contraseña debe ser diferente de la actual");
        }
        authPasswordResetRepository.deleteByUserId(userId);
        replacePassword(authAccount, request.newPassword(), LocalDateTime.now(ZoneOffset.UTC));
    }

    @Transactional
    public void setPassword(Long userId, UUID familyId, String role, SetPasswordRequest request) {
        Jwt googleJwt;
        try {
            googleJwt = googleIdTokenVerifier.verify(request.idToken());
            authOAuthChallengeService.consume(googleJwt.getClaimAsString("nonce"), AuthAccountProvider.GOOGLE, AuthSessionClientType.MOBILE);
        } catch (ResponseStatusException e) {
            if (e.getStatusCode().value() != 401) throw e;
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Verificación de Google inválida o expirada");
        }

        UserAccount userAccount = requireAuthenticatedUser(userId, familyId, role);
        if (authAccountRepository.existsByUserAccount_IdAndProvider(userId, AuthAccountProvider.EMAIL)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La cuenta ya dispone de contraseña local");
        }

        AuthAccount googleAccount = authAccountRepository
                .findByUserAccount_IdAndProvider(userId, AuthAccountProvider.GOOGLE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "La cuenta no dispone de una identidad de Google vinculada"));
        String googleSubject = googleJwt.getSubject();
        if (googleSubject == null || !googleSubject.equals(googleAccount.getProviderSubject())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La identidad de Google no corresponde al usuario autenticado");
        }

        authAccountRepository.save(
                AuthAccount.builder()
                        .userAccount(userAccount)
                        .provider(AuthAccountProvider.EMAIL)
                        .passwordHash(passwordEncoder.encode(request.newPassword()))
                        .build()
        );

        authPasswordResetRepository.deleteByUserId(userId);
        revokeSessionsAndNotify(userAccount, LocalDateTime.now(ZoneOffset.UTC));
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void replacePassword(AuthAccount authAccount, String newPassword, LocalDateTime now) {
        authAccount.updatePasswordHash(passwordEncoder.encode(newPassword));
        revokeSessionsAndNotify(authAccount.getUserAccount(), now);
    }

    private UserAccount requireAuthenticatedUser(Long userId, UUID familyId, String role) {
        UserAccount userAccount = userAccountRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión inválida"));
        if (!authSessionRepository.existsActiveSession(familyId, userId, UserAccountStatus.ACTIVE, role, LocalDateTime.now(ZoneOffset.UTC))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión inválida o expirada");
        }
        return userAccount;
    }

    private void revokeSessionsAndNotify(UserAccount userAccount, LocalDateTime now) {
        authSessionRepository.findAllByUserAccount_IdAndRevokedAtIsNull(userAccount.getId())
                .stream()
                .filter(session -> session.isActive(now))
                .forEach(session -> session.revoke(now, AuthSessionRevocationReason.PASSWORD_CHANGED));

        eventPublisher.publishEvent(new PasswordChangedEvent(userAccount.getEmail()));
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

    public record PasswordChangedEvent(String email) {}
}
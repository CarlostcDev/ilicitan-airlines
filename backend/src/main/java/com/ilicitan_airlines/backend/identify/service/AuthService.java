package com.ilicitan_airlines.backend.identify.service;

import com.ilicitan_airlines.backend.identify.dto.user.request.LoginRequest;
import com.ilicitan_airlines.backend.identify.dto.user.request.RegisterRequest;
import com.ilicitan_airlines.backend.identify.dto.user.response.AuthResponse;
import com.ilicitan_airlines.backend.identify.entity.AuthAccount;
import com.ilicitan_airlines.backend.identify.entity.AuthSession;
import com.ilicitan_airlines.backend.identify.entity.UserAccount;
import com.ilicitan_airlines.backend.identify.enums.AuthAccountProvider;
import com.ilicitan_airlines.backend.identify.enums.AuthSessionClientType;
import com.ilicitan_airlines.backend.identify.enums.AuthSessionRevocationReason;
import com.ilicitan_airlines.backend.identify.enums.UserAccountStatus;
import com.ilicitan_airlines.backend.identify.repository.AuthAccountRepository;
import com.ilicitan_airlines.backend.identify.repository.AuthSessionRepository;
import com.ilicitan_airlines.backend.identify.repository.RoleRepository;
import com.ilicitan_airlines.backend.identify.repository.UserAccountRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserAccountRepository userAccountRepository;
    private final AuthAccountRepository authAccountRepository;
    private final AuthSessionRepository authSessionRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final AuthEmailVerificationService authEmailVerificationService;

    @Value("${auth.refresh-token-expiration-days}")
    private long refreshTokenExpirationDays;

    private String dummyPasswordHash;

    @PostConstruct
    void init() {
        dummyPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Transactional
    public void register(RegisterRequest request) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        String email = authEmailVerificationService.consume(request.verificationToken(), now);

        if (userAccountRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo electrónico ya está registrado");
        }

        UserAccount userAccount = userAccountRepository.save(
            UserAccount.builder()
                .role(roleRepository.findByCode("USER").orElseThrow())
                .firstName(request.firstName().trim())
                .lastName(request.lastName().trim())
                .email(email)
                .phone(request.phone())
                .profilePhotoUrl("https://ilicitan-airlines.com/assets/default-avatar.png")
                .emailVerifiedAt(now)
                .status(UserAccountStatus.ACTIVE)
                .build()
        );
        authAccountRepository.save(
            AuthAccount.builder()
                .userAccount(userAccount)
                .provider(AuthAccountProvider.EMAIL)
                .passwordHash(passwordEncoder.encode(request.password()))
                .build()
        );
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        UserAccount userAccount = userAccountRepository.findByEmailIgnoreCase(request.email().trim()).orElse(null);
        AuthAccount authAccount = userAccount == null ? null :
                authAccountRepository.findByUserAccount_IdAndProvider(userAccount.getId(), AuthAccountProvider.EMAIL).orElse(null);
        if (!passwordEncoder.matches(request.password(), authAccount == null ?
                dummyPasswordHash : authAccount.getPasswordHash()) || authAccount == null ||
                userAccount.getStatus() != UserAccountStatus.ACTIVE || userAccount.getEmailVerifiedAt() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas");
        }
        return createSession(userAccount, UUID.randomUUID(), request.clientType(), LocalDateTime.now(ZoneOffset.UTC).plusDays(refreshTokenExpirationDays));
    }

    private AuthResponse createSession(UserAccount userAccount, UUID familyId, AuthSessionClientType clientType, LocalDateTime expiresAt) {
        String refreshToken = tokenService.generateOpaqueToken();
        authSessionRepository.save(
                AuthSession.builder()
                    .userAccount(userAccount)
                    .familyId(familyId)
                    .refreshTokenHash(tokenService.hashOpaqueToken(refreshToken))
                    .clientType(clientType)
                    .expiresAt(expiresAt)
                    .build()
        );
        return new AuthResponse(
                tokenService.generateAccessToken(userAccount, familyId),
                refreshToken,
                "Bearer",
                tokenService.getAccessTokenExpiresIn(),
                Math.max(0, Duration.between(LocalDateTime.now(ZoneOffset.UTC), expiresAt).getSeconds())
        );
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public AuthResponse refresh(String refreshToken, boolean fromCookie) {
        AuthSession session = lockSession(refreshToken).orElseThrow(this::invalidSession);
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        if (fromCookie != (session.getClientType() == AuthSessionClientType.WEB)) {
            throw invalidSession();
        }
        if (!session.isActive(now)) {
            if (session.getRevocationReason() == AuthSessionRevocationReason.ROTATED && session.getExpiresAt().isAfter(now)) {
                revokeFamily(session.getFamilyId(), now, AuthSessionRevocationReason.TOKEN_REUSE);
            }
            throw invalidSession();
        }
        if (session.getUserAccount().getStatus() != UserAccountStatus.ACTIVE || session.getUserAccount().getEmailVerifiedAt() == null) {
            revokeFamily(session.getFamilyId(), now, AuthSessionRevocationReason.ACCOUNT_DISABLED);
            throw invalidSession();
        }
        session.revoke(now, AuthSessionRevocationReason.ROTATED);
        return createSession(session.getUserAccount(), session.getFamilyId(), session.getClientType(), session.getExpiresAt()
        );
    }

    @Transactional
    public void logout(String refreshToken, boolean fromCookie) {
        lockSession(refreshToken)
            .filter(session -> fromCookie == (session.getClientType() == AuthSessionClientType.WEB))
            .ifPresent(session -> revokeFamily(
                session.getFamilyId(),
                LocalDateTime.now(ZoneOffset.UTC),
                AuthSessionRevocationReason.LOGOUT
            ));
    }

    private Optional<AuthSession> lockSession(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank() || refreshToken.length() > 512) return Optional.empty();
        byte[] hash = tokenService.hashOpaqueToken(refreshToken);
        return authSessionRepository.findUserIdByRefreshTokenHash(hash)
                .flatMap(userAccountRepository::findByIdForUpdate)
                .flatMap(_ -> authSessionRepository.findByRefreshTokenHash(hash));
    }

    private void revokeFamily(UUID familyId, LocalDateTime now, AuthSessionRevocationReason reason) {
        authSessionRepository.findAllByFamilyIdAndRevokedAtIsNull(familyId).forEach(session -> session.revoke(now, reason));
    }

    private ResponseStatusException invalidSession() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión inválida o expirada");
    }
}
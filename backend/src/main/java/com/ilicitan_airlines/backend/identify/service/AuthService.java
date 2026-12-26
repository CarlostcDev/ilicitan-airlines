package com.ilicitan_airlines.backend.identify.service;

import com.ilicitan_airlines.backend.global.enums.RateLimitScope;
import com.ilicitan_airlines.backend.global.security.GoogleIdTokenVerifier;
import com.ilicitan_airlines.backend.global.service.RateLimitService;
import com.ilicitan_airlines.backend.identify.dto.user.request.GoogleLinkRequest;
import com.ilicitan_airlines.backend.identify.dto.user.request.GoogleLoginRequest;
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
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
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
    private final GoogleIdTokenVerifier googleIdTokenVerifier;
    private final AuthOAuthChallengeService authOAuthChallengeService;
    private final RateLimitService authRateLimitService;

    @Value("${auth.refresh-token-expiration-days}")
    private long refreshTokenExpirationDays;

    @Value("${auth.google-link.max-requests-per-account}")
    private int googleLinkMaxRequestsPerAccount;

    @Value("${auth.google-link.window-minutes}")
    private long googleLinkWindowMinutes;

    private String dummyPasswordHash;

    @PostConstruct
    void init() {
        dummyPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Transactional
    public boolean register(RegisterRequest request) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (!authEmailVerificationService.consume(email, request.verificationCode(), now)) {
            return false;
        }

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
                        .profilePhotoUrl("https://assets.ilicitan-airlines.com/avatars/default.webp")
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

        return true;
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

    @Transactional
    public AuthResponse loginWithGoogle(GoogleLoginRequest request) {
        Jwt jwt = verifyGoogleToken(request.idToken());
        UserAccount userAccount = authAccountRepository
                .findByProviderAndProviderSubject(AuthAccountProvider.GOOGLE, jwt.getSubject())
                .map(account -> userAccountRepository.findByIdForUpdate(account.getUserAccount().getId())
                        .orElseThrow(this::invalidSession))
                .orElseGet(() -> registerWithGoogle(jwt));
        if (userAccount.getStatus() != UserAccountStatus.ACTIVE || userAccount.getEmailVerifiedAt() == null) {
            throw invalidSession();
        }
        return createSession(
                userAccount,
                UUID.randomUUID(),
                AuthSessionClientType.MOBILE,
                LocalDateTime.now(ZoneOffset.UTC).plusDays(refreshTokenExpirationDays)
        );
    }

    @Transactional
    public AuthResponse linkGoogleAccount(GoogleLinkRequest request) {
        Jwt jwt = verifyGoogleToken(request.idToken());
        String email = jwt.getClaimAsString("email");
        String subject = jwt.getSubject();
        if (!StringUtils.hasText(email) || !StringUtils.hasText(subject)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identidad de Google inválida");
        }
        email = email.trim().toLowerCase(Locale.ROOT);
        if (!email.endsWith("@gmail.com") && !StringUtils.hasText(jwt.getClaimAsString("hd"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Se requiere una verificación adicional del correo electrónico");
        }
        if (!authRateLimitService.tryAcquireIndependent(
                RateLimitScope.GOOGLE_LINK_ACCOUNT,
                email,
                googleLinkMaxRequestsPerAccount,
                Duration.ofMinutes(googleLinkWindowMinutes)
        )) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Demasiados intentos de vinculación");
        }

        UserAccount userAccount = userAccountRepository.findByEmailIgnoreCase(email).orElseThrow(this::invalidSession);
        if (userAccount.getStatus() != UserAccountStatus.ACTIVE || userAccount.getEmailVerifiedAt() == null) {
            throw invalidSession();
        }
        AuthAccount authAccount = authAccountRepository
                .findByUserAccount_IdAndProvider(userAccount.getId(), AuthAccountProvider.EMAIL)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "La cuenta no dispone de contraseña local"));
        if (!passwordEncoder.matches(request.password(), authAccount.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Contraseña incorrecta");
        }
        if (authAccountRepository.findByProviderAndProviderSubject(AuthAccountProvider.GOOGLE, subject).isPresent()
                || authAccountRepository.findByUserAccount_IdAndProvider(userAccount.getId(), AuthAccountProvider.GOOGLE).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La cuenta de Google ya está vinculada");
        }
        authAccountRepository.save(
            AuthAccount.builder()
                .userAccount(userAccount)
                .provider(AuthAccountProvider.GOOGLE)
                .providerSubject(subject)
                .build()
        );
        userAccount.updateProfilePhotoIfDefault(jwt.getClaimAsString("picture"));
        return createSession(
                userAccount,
                UUID.randomUUID(),
                AuthSessionClientType.MOBILE,
                LocalDateTime.now(ZoneOffset.UTC).plusDays(refreshTokenExpirationDays)
        );
    }

    private UserAccount registerWithGoogle(Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        if (!StringUtils.hasText(email)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo electrónico de Google inválido");
        }
        email = email.trim().toLowerCase(Locale.ROOT);
        String firstName = jwt.getClaimAsString("given_name");
        String lastName = jwt.getClaimAsString("family_name");
        String picture = jwt.getClaimAsString("picture");
        if (!email.endsWith("@gmail.com") && !StringUtils.hasText(jwt.getClaimAsString("hd"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Se requiere una verificación adicional del correo electrónico");
        }
        if (userAccountRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo electrónico ya pertenece a otra cuenta");
        }
        if (!StringUtils.hasText(firstName) || firstName.trim().length() > 50 ||
                !StringUtils.hasText(lastName) || lastName.trim().length() > 100 || email.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos del perfil de Google incompletos o inválidos");
        }
        UserAccount userAccount = userAccountRepository.save(
                UserAccount.builder()
                        .role(roleRepository.findByCode("USER").orElseThrow())
                        .firstName(firstName.trim())
                        .lastName(lastName.trim())
                        .email(email)
                        .profilePhotoUrl(StringUtils.hasText(picture) && picture.startsWith("https://") && picture.length() <= 500
                                ? picture : "https://ilicitan-airlines.com/assets/default-avatar.png")
                        .emailVerifiedAt(LocalDateTime.now(ZoneOffset.UTC))
                        .status(UserAccountStatus.ACTIVE)
                        .build()
        );
        authAccountRepository.save(
                AuthAccount.builder()
                        .userAccount(userAccount)
                        .provider(AuthAccountProvider.GOOGLE)
                        .providerSubject(jwt.getSubject())
                        .build()
        );
        return userAccount;
    }

    private Jwt verifyGoogleToken(String idToken) {
        Jwt jwt = googleIdTokenVerifier.verify(idToken);
        authOAuthChallengeService.consume(jwt.getClaimAsString("nonce"), AuthAccountProvider.GOOGLE, AuthSessionClientType.MOBILE);
        return jwt;
    }

    private void revokeFamily(UUID familyId, LocalDateTime now, AuthSessionRevocationReason reason) {
        authSessionRepository.findAllByFamilyIdAndRevokedAtIsNull(familyId).forEach(session -> session.revoke(now, reason));
    }

    private ResponseStatusException invalidSession() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión inválida o expirada");
    }
}
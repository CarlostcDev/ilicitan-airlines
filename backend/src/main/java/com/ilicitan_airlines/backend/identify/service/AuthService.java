package com.ilicitan_airlines.backend.identify.service;

import com.ilicitan_airlines.backend.identify.dto.user.request.LoginRequest;
import com.ilicitan_airlines.backend.identify.dto.user.request.RegisterRequest;
import com.ilicitan_airlines.backend.identify.dto.user.response.AuthResponse;
import com.ilicitan_airlines.backend.identify.entity.*;
import com.ilicitan_airlines.backend.identify.enums.*;
import com.ilicitan_airlines.backend.identify.repository.*;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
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

    @Value("${auth.refresh-token-expiration-days}")
    private long refreshTokenExpirationDays;

    private String dummyPasswordHash;

    @PostConstruct
    void init() {
        dummyPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Transactional
    public void register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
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
                dummyPasswordHash : authAccount.getPasswordHash()) || authAccount == null || userAccount.getStatus() != UserAccountStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas");
        }
        return createSession(userAccount, UUID.randomUUID(), request.clientType(), LocalDateTime.now(ZoneOffset.UTC).plusDays(refreshTokenExpirationDays));
    }

    private AuthResponse createSession(UserAccount userAccount, UUID familyId, AuthSessionClientType clientType, LocalDateTime expiresAt) {
        String refreshToken = tokenService.generateRefreshToken();
        authSessionRepository.save(
                AuthSession.builder()
                    .userAccount(userAccount)
                    .familyId(familyId)
                    .refreshTokenHash(tokenService.hashRefreshToken(refreshToken))
                    .clientType(clientType)
                    .expiresAt(expiresAt)
                    .build()
        );
        return new AuthResponse(tokenService.generateAccessToken(userAccount, familyId), refreshToken, "Bearer", tokenService.getAccessTokenExpiresIn()
        );
    }
}
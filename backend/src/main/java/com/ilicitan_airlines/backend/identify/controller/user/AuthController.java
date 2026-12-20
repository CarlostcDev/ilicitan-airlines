package com.ilicitan_airlines.backend.identify.controller.user;

import com.ilicitan_airlines.backend.identify.dto.user.request.*;
import com.ilicitan_airlines.backend.identify.dto.user.response.AuthResponse;
import com.ilicitan_airlines.backend.identify.enums.AuthRateLimitScope;
import com.ilicitan_airlines.backend.identify.enums.AuthSessionClientType;
import com.ilicitan_airlines.backend.identify.service.AuthEmailVerificationService;
import com.ilicitan_airlines.backend.identify.service.AuthPasswordResetService;
import com.ilicitan_airlines.backend.identify.service.AuthRateLimitService;
import com.ilicitan_airlines.backend.identify.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.Locale;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Account authentication and session management")
public class AuthController {
    private final AuthEmailVerificationService authEmailVerificationService;
    private static final String REFRESH_COOKIE = "__Host-refresh-token";
    private final AuthService authService;
    private final AuthRateLimitService authRateLimitService;
    private final AuthPasswordResetService authPasswordResetService;

    @Value("${auth.email-verification.max-requests-per-ip}")
    private int maxRequestsPerIp;

    @Value("${auth.email-verification.ip-window-minutes}")
    private long ipWindowMinutes;

    @Value("${auth.login.max-requests-per-ip}")
    private int loginMaxRequestsPerIp;

    @Value("${auth.login.max-requests-per-account}")
    private int loginMaxRequestsPerAccount;

    @Value("${auth.login.window-minutes}")
    private long loginWindowMinutes;

    @Value("${auth.password-reset.max-requests-per-ip}")
    private int passwordResetMaxRequestsPerIp;

    @Value("${auth.password-reset.max-confirmations-per-ip}")
    private int passwordResetMaxConfirmationsPerIp;

    @Value("${auth.password-reset.ip-window-minutes}")
    private long passwordResetIpWindowMinutes;

    @PostMapping("/email-verification/request")
    @Operation(summary = "Solicitar la verificación del correo electrónico")
    public ResponseEntity<Void> requestEmailVerification(
            @Valid @RequestBody EmailVerificationRequest request,
            @RequestHeader("CF-Connecting-IP") String ip
    ) {
        if (!authRateLimitService.tryAcquire(AuthRateLimitScope.EMAIL_VERIFICATION_IP, ip, maxRequestsPerIp, Duration.ofMinutes(ipWindowMinutes))) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        authEmailVerificationService.requestVerification(request);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar una cuenta")
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request, @RequestHeader("CF-Connecting-IP") String ip) {
        Duration window = Duration.ofMinutes(loginWindowMinutes);
        if (!authRateLimitService.tryAcquire(AuthRateLimitScope.LOGIN_IP, ip, loginMaxRequestsPerIp, window)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        if (!authRateLimitService.tryAcquire(AuthRateLimitScope.LOGIN_ACCOUNT, request.email().trim().toLowerCase(Locale.ROOT), loginMaxRequestsPerAccount, window)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        return tokenResponse(authService.login(request), request.clientType() == AuthSessionClientType.WEB);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar una sesión")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = REFRESH_COOKIE, required = false) String cookie,
            @Valid @RequestBody(required = false) RefreshTokenRequest request
    ) {
        return tokenResponse(authService.refresh(resolveRefreshToken(cookie, request), cookie != null), cookie != null);
    }

    @PostMapping("/logout")
    @Operation(summary = "Cerrar sesión")
    public ResponseEntity<Void> logout(
            @CookieValue(name = REFRESH_COOKIE, required = false) String cookie,
            @Valid @RequestBody(required = false) RefreshTokenRequest request
    ) {
        authService.logout(resolveRefreshToken(cookie, request), cookie != null);
        if (cookie != null) {
            return ResponseEntity.noContent()
                    .header(HttpHeaders.SET_COOKIE, refreshCookie("", 0).toString())
                    .build();
        }
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/password-reset/request")
    @Operation(summary = "Solicitar la recuperación de contraseña")
    public ResponseEntity<Void> requestPasswordReset(
            @Valid @RequestBody PasswordResetRequest request,
            @RequestHeader("CF-Connecting-IP") String ip
    ) {
        if (!authRateLimitService.tryAcquire(AuthRateLimitScope.PASSWORD_RESET_IP, ip, passwordResetMaxRequestsPerIp, Duration.ofMinutes(passwordResetIpWindowMinutes))) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        authPasswordResetService.requestReset(request);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/password-reset/confirm")
    @Operation(summary = "Restablecer la contraseña de una cuenta")
    public ResponseEntity<Void> confirmPasswordReset(
            @Valid @RequestBody PasswordResetConfirmRequest request,
            @RequestHeader("CF-Connecting-IP") String ip
    ) {
        if (!authRateLimitService.tryAcquire(AuthRateLimitScope.PASSWORD_RESET_CONFIRM_IP, ip, passwordResetMaxConfirmationsPerIp, Duration.ofMinutes(passwordResetIpWindowMinutes))) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        authPasswordResetService.confirmReset(request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/csrf")
    @Operation(summary = "Obtener el token CSRF")
    public ResponseEntity<CsrfToken> csrf(CsrfToken csrfToken) {
        return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .body(csrfToken);
    }

    private ResponseEntity<AuthResponse> tokenResponse(AuthResponse response, boolean webClient) {
        if (!webClient) return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(response);
        return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .header(HttpHeaders.SET_COOKIE, refreshCookie(response.refreshToken(), response.refreshExpiresIn()).toString())
            .body(new AuthResponse(
                response.accessToken(),
                null,
                response.tokenType(),
                response.expiresIn(),
                response.refreshExpiresIn()
            ));
    }

    private ResponseCookie refreshCookie(String token, long expiresIn) {
        return ResponseCookie.from(REFRESH_COOKIE, token)
            .httpOnly(true)
            .secure(true)
            .sameSite("Strict")
            .path("/")
            .maxAge(expiresIn)
            .build();
    }

    private String resolveRefreshToken(String cookie, RefreshTokenRequest request) {
        if (cookie != null && request != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Se ha proporcionado más de un refresh token");
        }
        return cookie != null ? cookie : request != null ? request.refreshToken() : null;
    }
}
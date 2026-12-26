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
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.ilicitan_airlines.backend.identify.service.AuthPasswordService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import com.ilicitan_airlines.backend.identify.dto.user.response.OAuthChallengeResponse;
import com.ilicitan_airlines.backend.identify.enums.AuthAccountProvider;
import com.ilicitan_airlines.backend.identify.service.AuthOAuthChallengeService;
import java.util.UUID;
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
    private final AuthPasswordService authPasswordService;
    private final AuthOAuthChallengeService authOAuthChallengeService;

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

    @Value("${auth.password-change.max-requests-per-ip}")
    private int passwordChangeMaxRequestsPerIp;

    @Value("${auth.password-change.max-requests-per-account}")
    private int passwordChangeMaxRequestsPerAccount;

    @Value("${auth.password-change.window-minutes}")
    private long passwordChangeWindowMinutes;

    @Value("${auth.oauth-challenge.max-requests-per-ip}")
    private int oauthChallengeMaxRequestsPerIp;

    @Value("${auth.oauth-challenge.window-minutes}")
    private long oauthChallengeWindowMinutes;

    @Value("${auth.google.max-requests-per-ip}")
    private int googleMaxRequestsPerIp;

    @Value("${auth.google.window-minutes}")
    private long googleWindowMinutes;

    @Value("${auth.google-link.max-requests-per-ip}")
    private int googleLinkMaxRequestsPerIp;

    @Value("${auth.google-link.window-minutes}")
    private long googleLinkWindowMinutes;

    @Value("${auth.email-verification.max-confirmations-per-ip}")
    private int maxConfirmationsPerIp;

    @PostMapping("/email-verification/request")
    @Operation(summary = "Solicitar la verificación del correo electrónico")
    public ResponseEntity<Void> requestEmailVerification(
            @Valid @RequestBody EmailVerificationRequest request,
            @Parameter(hidden = true) @RequestHeader("CF-Connecting-IP") String ip
    ) {
        if (!authRateLimitService.tryAcquire(AuthRateLimitScope.EMAIL_VERIFICATION_IP, ip, maxRequestsPerIp, Duration.ofMinutes(ipWindowMinutes))) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        authEmailVerificationService.requestVerification(request);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar una cuenta")
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequest request, @RequestHeader("CF-Connecting-IP") String ip) {
        if (!authRateLimitService.tryAcquire(AuthRateLimitScope.EMAIL_VERIFICATION_CONFIRM_IP, ip, maxConfirmationsPerIp, Duration.ofMinutes(ipWindowMinutes))) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        if (!authService.register(request)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Código de verificación inválido o expirado");
        }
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
        if (!authPasswordResetService.confirmReset(request)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Código de recuperación inválido o expirado");
        }
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/password/change")
    @Operation(summary = "Cambiar la contraseña del usuario autenticado")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ChangePasswordRequest request,
            @RequestHeader("CF-Connecting-IP") String ip,
            @CookieValue(name = REFRESH_COOKIE, required = false) String cookie
    ) {
        return updatePassword(jwt, ip, cookie,
                (userId, familyId, role) -> authPasswordService.changePassword(userId, familyId, role, request));
    }

    @PostMapping("/password/set")
    @Operation(summary = "Establecer una contraseña local para el usuario autenticado")
    public ResponseEntity<Void> setPassword(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody SetPasswordRequest request,
            @RequestHeader("CF-Connecting-IP") String ip,
            @CookieValue(name = REFRESH_COOKIE, required = false) String cookie
    ) {
        return updatePassword(jwt, ip, cookie,
                (userId, familyId, role) -> authPasswordService.setPassword(userId, familyId, role, request));
    }

    @PostMapping("/google/challenge")
    @Operation(summary = "Solicitar un desafío de autenticación con Google")
    public ResponseEntity<OAuthChallengeResponse> requestGoogleChallenge(@RequestHeader("CF-Connecting-IP") String ip) {
        if (!authRateLimitService.tryAcquire(AuthRateLimitScope.OAUTH_CHALLENGE_IP, ip, oauthChallengeMaxRequestsPerIp, Duration.ofMinutes(oauthChallengeWindowMinutes))) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(authOAuthChallengeService.createChallenge(AuthAccountProvider.GOOGLE, AuthSessionClientType.MOBILE));
    }

    @PostMapping("/google/login")
    @Operation(summary = "Iniciar sesión o registrar una cuenta mediante Google")
    public ResponseEntity<AuthResponse> loginWithGoogle(
            @Valid @RequestBody GoogleLoginRequest request,
            @RequestHeader("CF-Connecting-IP") String ip
    ) {
        if (!authRateLimitService.tryAcquire(AuthRateLimitScope.GOOGLE_LOGIN_IP, ip, googleMaxRequestsPerIp, Duration.ofMinutes(googleWindowMinutes))) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        return tokenResponse(authService.loginWithGoogle(request), false);
    }

    @PostMapping("/google/link")
    @Operation(
            summary = "Vincular una cuenta de Google",
            description = "Vincula una identidad de Google con una cuenta existente mediante la verificación de su contraseña y genera una nueva sesión."
    )
    public ResponseEntity<AuthResponse> linkGoogleAccount(
            @Valid @RequestBody GoogleLinkRequest request,
            @RequestHeader("CF-Connecting-IP") String ip
    ) {
        if (!authRateLimitService.tryAcquire(AuthRateLimitScope.GOOGLE_LINK_IP, ip, googleLinkMaxRequestsPerIp, Duration.ofMinutes(googleLinkWindowMinutes))) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }

        return tokenResponse(authService.linkGoogleAccount(request), false);
    }

    @GetMapping("/csrf")
    @Operation(summary = "Obtener el token CSRF")
    public ResponseEntity<CsrfToken> csrf(CsrfToken csrfToken) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(csrfToken);
    }

    private ResponseEntity<Void> updatePassword(Jwt jwt, String ip, String cookie, PasswordOperation operation) {
        String subject = jwt.getSubject();
        String sessionId = jwt.getClaimAsString("sid");
        String role = jwt.getClaimAsString("role");
        if (subject == null || sessionId == null || role == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión inválida");
        }
        Duration window = Duration.ofMinutes(passwordChangeWindowMinutes);
        if (!authRateLimitService.tryAcquire(AuthRateLimitScope.PASSWORD_CHANGE_IP, ip, passwordChangeMaxRequestsPerIp, window)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        if (!authRateLimitService.tryAcquire(AuthRateLimitScope.PASSWORD_CHANGE_ACCOUNT, subject, passwordChangeMaxRequestsPerAccount, window)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        operation.execute(Long.valueOf(subject), UUID.fromString(sessionId), role);
        if (cookie != null) {
            return ResponseEntity.noContent()
                    .header(HttpHeaders.SET_COOKIE, refreshCookie("", 0).toString())
                    .build();
        }
        return ResponseEntity.noContent().build();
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

    @FunctionalInterface
    private interface PasswordOperation {
        void execute(Long userId, UUID familyId, String role);
    }
}
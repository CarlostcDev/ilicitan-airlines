package com.ilicitan_airlines.backend.identify.controller.user;

import com.ilicitan_airlines.backend.identify.dto.user.request.*;
import com.ilicitan_airlines.backend.identify.dto.user.response.AuthResponse;
import com.ilicitan_airlines.backend.identify.enums.AuthSessionClientType;
import com.ilicitan_airlines.backend.identify.service.AuthEmailVerificationService;
import com.ilicitan_airlines.backend.identify.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Account authentication and session management")
public class AuthController {
    private final AuthEmailVerificationService authEmailVerificationService;
    private static final String REFRESH_COOKIE = "__Host-refresh-token";
    private final AuthService authService;

    @PostMapping("/email-verification/request")
    @Operation(summary = "Solicitar la verificación del correo electrónico")
    public ResponseEntity<Void> requestEmailVerification(@Valid @RequestBody EmailVerificationRequest request) {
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
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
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
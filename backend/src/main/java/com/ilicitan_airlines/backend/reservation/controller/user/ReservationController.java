package com.ilicitan_airlines.backend.reservation.controller.user;

import com.ilicitan_airlines.backend.global.enums.RateLimitScope;
import com.ilicitan_airlines.backend.global.service.RateLimitService;
import com.ilicitan_airlines.backend.reservation.dto.user.request.CreateReservationRequest;
import com.ilicitan_airlines.backend.reservation.dto.user.response.ReservationCheckoutResponse;
import com.ilicitan_airlines.backend.reservation.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.Locale;

@RestController
@RequiredArgsConstructor
@RequestMapping("/reservations")
@Tag(name = "Reservations", description = "Management and viewing of a user's reservations")
public class ReservationController {
    private final ReservationService reservationService;
    private final RateLimitService rateLimitService;

    @Value("${reservation.create.max-requests-per-ip}")
    private int maxRequestsPerIp;

    @Value("${reservation.create.max-requests-per-account}")
    private int maxRequestsPerAccount;

    @Value("${reservation.create.max-requests-per-email}")
    private int maxRequestsPerEmail;

    @Value("${reservation.create.window-minutes}")
    private long windowMinutes;

    @PostMapping
    @Operation(summary = "Crear una reserva pendiente de pago")
    public ResponseEntity<ReservationCheckoutResponse> createReservation(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateReservationRequest request,
            @Parameter(hidden = true) @RequestHeader("CF-Connecting-IP") String ip
    ) {
        Long userId = getUserId(jwt);

        if (ip.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dirección IP inválida");
        }

        Duration window = Duration.ofMinutes(windowMinutes);

        if (!rateLimitService.tryAcquire(RateLimitScope.RESERVATION_CREATE_IP, ip.trim(), maxRequestsPerIp, window)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
        }

        if (userId != null) {
            if (!rateLimitService.tryAcquire(RateLimitScope.RESERVATION_CREATE_ACCOUNT, userId.toString(), maxRequestsPerAccount, window)) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
            }
        } else {
            String email = request.contactEmail().trim().toLowerCase(Locale.ROOT);

            if (!rateLimitService.tryAcquire(RateLimitScope.RESERVATION_CREATE_EMAIL, email, maxRequestsPerEmail, window)) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
            }
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(reservationService.createReservation(userId, request));
    }

    private Long getUserId(Jwt jwt) {
        if (jwt == null) return null;

        String subject = jwt.getSubject();

        if (subject == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        try {
            return Long.valueOf(subject);
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }
}
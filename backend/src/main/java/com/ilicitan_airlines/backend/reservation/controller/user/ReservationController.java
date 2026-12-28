package com.ilicitan_airlines.backend.reservation.controller.user;

import com.ilicitan_airlines.backend.global.enums.RateLimitScope;
import com.ilicitan_airlines.backend.global.service.RateLimitService;
import com.ilicitan_airlines.backend.reservation.dto.user.request.CreateReservationRequest;
import com.ilicitan_airlines.backend.reservation.dto.user.request.ReservationAccessRequest;
import com.ilicitan_airlines.backend.reservation.dto.user.response.*;
import com.ilicitan_airlines.backend.reservation.service.ReservationAccessService;
import com.ilicitan_airlines.backend.reservation.service.ReservationQueryService;
import com.ilicitan_airlines.backend.reservation.service.ReservationCancellationService;
import com.ilicitan_airlines.backend.reservation.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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
    private final ReservationAccessService accessService;
    private final ReservationQueryService queryService;
    private final ReservationCancellationService cancellationService;
    private final RateLimitService rateLimitService;

    @Value("${reservation.create.max-requests-per-ip}")
    private int maxRequestsPerIp;

    @Value("${reservation.create.max-requests-per-account}")
    private int maxRequestsPerAccount;

    @Value("${reservation.create.max-requests-per-email}")
    private int maxRequestsPerEmail;

    @Value("${reservation.create.window-minutes}")
    private long windowMinutes;

    @GetMapping
    @Operation(summary = "Obtener reservas de la cuenta autenticada", description = "Lista paginada de reservas propias, incluidos todos sus trayectos", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ReservationPageResponse> getReservations(@AuthenticationPrincipal Jwt jwt,
                                                                  @RequestParam(defaultValue = "0") int page,
                                                                  @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(queryService.getReservations(jwt, page, size));
    }

    @PostMapping("/access")
    @Operation(summary = "Añadir una reserva mediante localizador y pasajero", description = "Verifica los datos y emite una credencial temporal específica de la reserva")
    public ResponseEntity<ReservationAccessResponse> openReservation(@Valid @RequestBody ReservationAccessRequest request,
                                                                      @Parameter(hidden = true) @RequestHeader("CF-Connecting-IP") String ip) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(accessService.open(request, ip));
    }

    @GetMapping("/{reservationId}")
    @Operation(summary = "Consultar una reserva", description = "Requiere ser propietario autenticado o presentar la credencial de la reserva", security = {@SecurityRequirement(name = "bearerAuth"), @SecurityRequirement(name = "reservationAccess")})
    public ResponseEntity<ReservationDetailResponse> getReservation(@AuthenticationPrincipal Jwt jwt, @PathVariable Long reservationId,
                                                                    @RequestHeader(value = "X-Reservation-Token", required = false) String token) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(queryService.getReservation(reservationId, jwt, token));
    }

    @PostMapping("/{reservationId}/cancel")
    @Operation(summary = "Cancelar una reserva completa", description = "Solo antes de realizar cualquier check-in; solicita el reembolso de los segmentos reembolsables", security = {@SecurityRequirement(name = "bearerAuth"), @SecurityRequirement(name = "reservationAccess")})
    public ResponseEntity<ReservationCancellationResponse> cancelReservation(@AuthenticationPrincipal Jwt jwt, @PathVariable Long reservationId,
                                                                             @RequestHeader(value = "X-Reservation-Token", required = false) String token) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(cancellationService.cancel(reservationId, jwt, token));
    }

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
            if (request.contactEmail() == null || request.contactEmail().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo de contacto es obligatorio para invitados");
            }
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
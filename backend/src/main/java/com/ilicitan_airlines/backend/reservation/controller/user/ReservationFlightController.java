package com.ilicitan_airlines.backend.reservation.controller.user;

import com.ilicitan_airlines.backend.reservation.dto.user.response.ReservationFlightResponse;
import com.ilicitan_airlines.backend.reservation.service.ReservationFlightService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/reservations/{reservationId}/flights")
@Tag(name = "Reservation flights", description = "Trayectos contratados dentro de una reserva")
public class ReservationFlightController {
    private final ReservationFlightService reservationFlightService;

    @GetMapping
    @Operation(summary = "Consultar los vuelos de una reserva", security = {@SecurityRequirement(name = "bearerAuth"), @SecurityRequirement(name = "reservationAccess")})
    public ResponseEntity<List<ReservationFlightResponse>> getAll(@PathVariable Long reservationId, @AuthenticationPrincipal Jwt jwt,
                                                                  @RequestHeader(value = "X-Reservation-Token", required = false) String token) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(reservationFlightService.getAll(reservationId, jwt, token));
    }

    @GetMapping("/{segmentId}")
    @Operation(summary = "Consultar un trayecto reservado", security = {@SecurityRequirement(name = "bearerAuth"), @SecurityRequirement(name = "reservationAccess")})
    public ResponseEntity<ReservationFlightResponse> get(@PathVariable Long reservationId, @PathVariable Long segmentId,
                                                          @AuthenticationPrincipal Jwt jwt,
                                                          @RequestHeader(value = "X-Reservation-Token", required = false) String token) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(reservationFlightService.get(reservationId, segmentId, jwt, token));
    }
}

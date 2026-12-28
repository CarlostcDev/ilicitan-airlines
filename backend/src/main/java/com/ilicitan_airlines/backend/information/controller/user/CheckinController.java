package com.ilicitan_airlines.backend.information.controller.user;

import com.ilicitan_airlines.backend.information.dto.user.response.CheckinResponse;
import com.ilicitan_airlines.backend.information.service.CheckinService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/reservations/{reservationId}/flights/{segmentId}/checkin")
@Tag(name = "Check-in", description = "Check-in conjunto por trayecto con tarjetas individuales")
public class CheckinController {
    private final CheckinService checkinService;

    @GetMapping
    @Operation(summary = "Consultar disponibilidad y estado del check-in", security = {@SecurityRequirement(name = "bearerAuth"), @SecurityRequirement(name = "reservationAccess")})
    public ResponseEntity<CheckinResponse> get(@PathVariable Long reservationId, @PathVariable Long segmentId,
                                               @AuthenticationPrincipal Jwt jwt,
                                               @RequestHeader(value = "X-Reservation-Token", required = false) String token) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(checkinService.get(reservationId, segmentId, jwt, token));
    }

    @PostMapping
    @Operation(summary = "Realizar el check-in de todos los pasajeros del vuelo", description = "Entre 48 horas y 60 minutos antes de la salida programada. Operación atómica e idempotente", security = {@SecurityRequirement(name = "bearerAuth"), @SecurityRequirement(name = "reservationAccess")})
    public ResponseEntity<CheckinResponse> complete(@PathVariable Long reservationId, @PathVariable Long segmentId,
                                                    @AuthenticationPrincipal Jwt jwt,
                                                    @RequestHeader(value = "X-Reservation-Token", required = false) String token) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(checkinService.complete(reservationId, segmentId, jwt, token));
    }
}

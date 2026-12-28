package com.ilicitan_airlines.backend.information.controller.user;

import com.ilicitan_airlines.backend.information.dto.user.response.BoardingPassResponse;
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
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/reservations/{reservationId}/flights/{segmentId}/boarding-passes")
@Tag(name = "Boarding passes", description = "Tarjetas de embarque de los pasajeros de un vuelo reservado")
public class BoardingPassController {
    private final CheckinService checkinService;

    @GetMapping
    @Operation(summary = "Obtener las tarjetas de embarque", description = "El contenido BCBP de cada tarjeta debe representarse como código QR en el cliente", security = {@SecurityRequirement(name = "bearerAuth"), @SecurityRequirement(name = "reservationAccess")})
    public ResponseEntity<List<BoardingPassResponse>> get(@PathVariable Long reservationId, @PathVariable Long segmentId,
                                                          @AuthenticationPrincipal Jwt jwt,
                                                          @RequestHeader(value = "X-Reservation-Token", required = false) String token) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(checkinService.get(reservationId, segmentId, jwt, token).boardingPasses());
    }
}

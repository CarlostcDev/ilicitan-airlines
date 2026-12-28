package com.ilicitan_airlines.backend.information.controller.user;

import com.ilicitan_airlines.backend.information.dto.user.request.ApiDataRequest;
import com.ilicitan_airlines.backend.information.dto.user.response.ApiDataResponse;
import com.ilicitan_airlines.backend.information.service.ApiDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/reservations/{reservationId}/tickets/{ticketId}/api-data")
@Tag(name = "Passenger API Data", description = "Información anticipada por pasajero y vuelo")
public class ApiDataController {
    private final ApiDataService apiDataService;

    @GetMapping
    @Operation(summary = "Consultar los datos de viaje de un billete", description = "Acceso mediante cuenta propietaria o credencial de la reserva", security = {@SecurityRequirement(name = "bearerAuth"), @SecurityRequirement(name = "reservationAccess")})
    public ResponseEntity<ApiDataResponse> get(@PathVariable Long reservationId, @PathVariable Long ticketId,
                                               @AuthenticationPrincipal Jwt jwt,
                                               @RequestHeader(value = "X-Reservation-Token", required = false) String token) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(apiDataService.get(reservationId, ticketId, jwt, token));
    }

    @PutMapping
    @Operation(summary = "Modificar los datos de viaje de un pasajero", description = "La modificación únicamente se aplica al vuelo del billete y solo antes del check-in", security = {@SecurityRequirement(name = "bearerAuth"), @SecurityRequirement(name = "reservationAccess")})
    public ResponseEntity<ApiDataResponse> update(@PathVariable Long reservationId, @PathVariable Long ticketId,
                                                  @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ApiDataRequest request,
                                                  @RequestHeader(value = "X-Reservation-Token", required = false) String token) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(apiDataService.update(reservationId, ticketId, request, jwt, token));
    }
}

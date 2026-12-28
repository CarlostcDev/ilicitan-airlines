package com.ilicitan_airlines.backend.flight.controller.admin;

import com.ilicitan_airlines.backend.flight.service.FlightService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/flights")
@Tag(name = "Flight administration", description = "Operaciones administrativas de vuelos")
public class FlightAdminController {
    private final FlightService flightService;

    @PostMapping("/{flightId}/boarding")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Iniciar el embarque del vuelo", description = "Cambia el estado a BOARDING después del cierre del check-in y antes de la salida", security = @SecurityRequirement(name = "bearerAuth"))
    public void startBoarding(@PathVariable Long flightId) {
        flightService.startBoarding(flightId);
    }
}

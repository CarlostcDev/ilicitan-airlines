package com.ilicitan_airlines.backend.location.controller.user;

import io.swagger.v3.oas.annotations.Operation;

import com.ilicitan_airlines.backend.location.dto.user.response.AirportUserResponse;
import com.ilicitan_airlines.backend.location.service.AirportService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/airports")
@Tag(name = "Airports", description = "Origin and destination airports for the flights")
public class AirportController {
    private final AirportService airportService;

    @GetMapping("/departures")
    @Operation(summary = "Consultar aeropuertos con vuelos de salida disponibles")
    public ResponseEntity<List<AirportUserResponse>> findAllActiveDepartureAirports() {
        return ResponseEntity.ok(airportService.findAllActiveDepartureAirports());
    }

    @GetMapping("/departures/{id}")
    @Operation(summary = "Consultar destinos disponibles desde el aeropuerto seleccionado")
    public ResponseEntity<List<AirportUserResponse>> findAllActiveArrivalAirports(@PathVariable Long id) {
        return ResponseEntity.ok(airportService.findAllActiveArrivalAirports(id));
    }
}
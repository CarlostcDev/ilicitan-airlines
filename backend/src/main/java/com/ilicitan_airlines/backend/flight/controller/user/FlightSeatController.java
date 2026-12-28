package com.ilicitan_airlines.backend.flight.controller.user;

import com.ilicitan_airlines.backend.flight.dto.user.response.SeatMapResponse;
import com.ilicitan_airlines.backend.flight.service.FlightSeatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/flight-seats")
@Tag(name = "Flight Seats", description = "Flight seat search")
public class FlightSeatController {
    private final FlightSeatService flightSeatService;

    @GetMapping("/{flightId}")
    @Operation(summary = "Consultar el mapa de asientos", description = "Devuelve los asientos físicos y su precio de selección según la tarifa comercial")
    public ResponseEntity<SeatMapResponse> getSeatMap(@PathVariable Long flightId, @RequestParam String cabinClass, @RequestParam Long commercialFareId) {
        return ResponseEntity.ok(flightSeatService.getSeatMap(flightId, cabinClass, commercialFareId));
    }
}
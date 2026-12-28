package com.ilicitan_airlines.backend.flight.dto.user.response;

import io.swagger.v3.oas.annotations.media.Schema;

import com.ilicitan_airlines.backend.location.dto.user.response.AirportUserResponse;

import java.math.BigDecimal;

@Schema(description = "Destino disponible y su precio mínimo")
public record GlobalFlightDestinationResponse(
        @Schema(description = "Aeropuerto de destino")
        AirportUserResponse airport,
        @Schema(description = "Precio mínimo del itinerario para todos los pasajeros, en EUR", example = "119.98")
        BigDecimal cheapestPrice
) {}
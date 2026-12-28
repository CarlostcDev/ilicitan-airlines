package com.ilicitan_airlines.backend.flight.dto.user.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Precio y disponibilidad compartida de una clase de cabina, con sus tarifas comerciales")
public record FlightFareOptionResponse(
        @Schema(description = "Identificador de la tarifa base del vuelo", example = "42") Long id,
        @Schema(description = "Código de clase de cabina", example = "ECONOMY") String cabinClassCode,
        @Schema(description = "Nombre de clase de cabina", example = "Economy") String cabinClassName,
        @Schema(description = "Plazas libres compartidas por todas las tarifas comerciales", example = "12") Integer availableSeats,
        @Schema(description = "Precio base por pasajero en EUR", example = "79.99") BigDecimal basePrice,
        @Schema(description = "Precio base para todos los pasajeros en EUR", example = "159.98") BigDecimal totalBasePrice,
        @Schema(description = "Equipaje incluido en kilogramos", example = "7.00") BigDecimal baggageAllowance,
        @Schema(description = "Opciones comerciales disponibles") List<CommercialFareOptionResponse> commercialFares
) {}

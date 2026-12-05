package com.ilicitan_airlines.backend.flight.dto.user.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(name = "FlightFareOptionResponse", description = "Información de la tarifa y disponibilidad de una clase de cabina para un vuelo")
public record FlightFareOptionResponse(
        @Schema(description = "Identificador único de la tarifa", example = "1")
        Long id,

        @Schema(description = "Código de la tarifa", example = "ECONOMY")
        String fareCode,

        @Schema(description = "Código de la clase de cabina", example = "ECONOMY")
        String cabinClassCode,

        @Schema(description = "Nombre de la clase de cabina", example = "Economy")
        String cabinClassName,

        @Schema(description = "Número de asientos disponibles", example = "12")
        Integer availableSeats,

        @Schema(description = "Precio base por pasajero", example = "420.50")
        BigDecimal basePrice,

        @Schema(description = "Precio base total para los pasajeros solicitados", example = "841.00")
        BigDecimal totalBasePrice,

        @Schema(description = "Código ISO 4217 de la moneda", example = "EUR")
        String currency,

        @Schema(description = "Equipaje incluido en kilogramos", example = "7.00")
        BigDecimal baggageAllowance,

        @Schema(description = "Indica si la tarifa permite reembolsos", example = "false")
        Boolean refundable,

        @Schema(description = "Indica si la tarifa permite cambios", example = "true")
        Boolean changeable
) {}
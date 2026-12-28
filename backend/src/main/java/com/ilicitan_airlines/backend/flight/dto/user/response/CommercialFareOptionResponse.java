package com.ilicitan_airlines.backend.flight.dto.user.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Tarifa comercial aplicable a la clase de cabina seleccionada")
public record CommercialFareOptionResponse(
        @Schema(description = "Identificador de la tarifa comercial", example = "2") Long id,
        @Schema(description = "Código comercial", example = "FLEX", allowableValues = {"BASIC", "FLEX", "PLUS"}) String code,
        @Schema(description = "Suplemento por pasajero en EUR", example = "100.00") BigDecimal surcharge,
        @Schema(description = "Precio por pasajero en EUR antes de extras", example = "179.99") BigDecimal price,
        @Schema(description = "Precio para todos los pasajeros antes de extras", example = "359.98") BigDecimal totalPrice,
        @Schema(description = "Admite reembolso voluntario") Boolean refundable,
        @Schema(description = "Admite cambio voluntario de vuelo") Boolean changeable,
        @Schema(description = "Starlink incluido si el avión dispone del servicio") Boolean starlink,
        @Schema(description = "Incluye selección de asiento") Boolean freeSeatSelection,
        @Schema(description = "Incluye comida") Boolean freeMeal
) {}

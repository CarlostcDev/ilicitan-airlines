package com.ilicitan_airlines.backend.information.dto.user.response;

import com.ilicitan_airlines.backend.information.enums.BaggageType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Equipaje contratado y precio histórico")
public record BookedBaggageResponse(
        @Schema(description = "Opción de equipaje", example = "3") Long baggageOptionId,
        @Schema(description = "Nombre de la opción", example = "Equipaje facturado") String name,
        BaggageType type,
        @Schema(description = "Número de piezas", example = "1") Byte quantity,
        @Schema(description = "Peso en kilogramos", example = "23.00") BigDecimal weight,
        @Schema(description = "Precio unitario contratado en EUR", example = "39.99") BigDecimal unitPrice
) {}

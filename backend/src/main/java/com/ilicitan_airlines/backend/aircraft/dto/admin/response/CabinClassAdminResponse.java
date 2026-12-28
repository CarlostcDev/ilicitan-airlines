package com.ilicitan_airlines.backend.aircraft.dto.admin.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import java.math.BigDecimal;

@Builder
@Schema(description = "Clase de cabina disponible en la aerolínea")
public record CabinClassAdminResponse(
        @Schema(description = "Identificador de la clase", example = "1") Long id,
        @Schema(description = "Código de clase", example = "ECONOMY") String code,
        @Schema(description = "Nombre de clase", example = "Economy") String name,
        @Schema(description = "Precio de referencia de selección de asiento en EUR", example = "19.99") BigDecimal seatSelectionPrice
) {}

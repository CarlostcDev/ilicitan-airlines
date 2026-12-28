package com.ilicitan_airlines.backend.flight.dto.user.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Asiento físico de la aeronave y precio para la tarifa elegida")
public record FlightSeatResponse(
        @Schema(description = "Identificador físico del asiento, utilizado al reservar", example = "231") Long seatId,
        @Schema(description = "Fila del asiento", example = "14") Integer number,
        @Schema(description = "Letra del asiento", example = "A") Character letter,
        @Schema(description = "Posición visible del asiento", example = "14A") String value,
        @Schema(description = "Precio efectivo de selección de asiento en EUR", example = "19.99") BigDecimal price,
        @Schema(description = "Indica si el asiento está libre y no bloqueado", example = "true") Boolean available
) {}

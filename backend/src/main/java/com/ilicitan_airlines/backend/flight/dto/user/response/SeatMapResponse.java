package com.ilicitan_airlines.backend.flight.dto.user.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Mapa de asientos físicos de una clase de cabina")
public record SeatMapResponse(
        @Schema(description = "Primera fila de la clase", example = "10") Integer minRow,
        @Schema(description = "Última fila de la clase", example = "35") Integer maxRow,
        @Schema(description = "Última letra de asiento de la clase", example = "F") Character maxColumn,
        @Schema(description = "Asientos físicos, incluidos los no disponibles") List<FlightSeatResponse> seats
) {}

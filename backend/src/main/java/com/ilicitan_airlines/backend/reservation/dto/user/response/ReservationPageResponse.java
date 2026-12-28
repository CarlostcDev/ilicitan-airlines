package com.ilicitan_airlines.backend.reservation.dto.user.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Página de reservas pertenecientes al usuario autenticado")
public record ReservationPageResponse(
        List<ReservationSummaryResponse> reservations,
        @Schema(description = "Índice de página desde cero", example = "0") int page,
        @Schema(description = "Tamaño de página", example = "20") int size,
        @Schema(description = "Número total de reservas", example = "42") long totalElements,
        @Schema(description = "Número total de páginas", example = "3") int totalPages
) {}

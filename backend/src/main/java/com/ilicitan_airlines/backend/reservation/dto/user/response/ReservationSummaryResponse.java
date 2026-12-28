package com.ilicitan_airlines.backend.reservation.dto.user.response;

import com.ilicitan_airlines.backend.reservation.enums.ReservationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Schema(description = "Resumen de la reserva y sus trayectos")
public record ReservationSummaryResponse(
        @Schema(description = "Identificador interno", example = "51") Long id,
        @Schema(description = "Localizador de la reserva", example = "Q7K9MP") String bookingReference,
        @Schema(description = "Estado de la reserva") ReservationStatus status,
        @Schema(description = "Importe original de la reserva en EUR", example = "269.98") BigDecimal totalAmount,
        @Schema(description = "Fecha de creación en UTC") OffsetDateTime createdAtUtc,
        @Schema(description = "Trayectos contratados") List<ReservationFlightResponse> flights
) {}

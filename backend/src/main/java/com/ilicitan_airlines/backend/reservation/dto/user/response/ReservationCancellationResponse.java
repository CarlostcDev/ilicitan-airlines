package com.ilicitan_airlines.backend.reservation.dto.user.response;

import com.ilicitan_airlines.backend.payment.dto.user.response.RefundResponse;
import com.ilicitan_airlines.backend.reservation.enums.ReservationStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resultado de la cancelación completa, con solicitud de reembolso si procede")
public record ReservationCancellationResponse(
        @Schema(description = "Identificador de la reserva", example = "51") Long reservationId,
        @Schema(description = "Estado final de la reserva", example = "CANCELLED") ReservationStatus status,
        @Schema(description = "Reembolso de segmentos reembolsables; nulo si no hay importe que devolver") RefundResponse refund
) {}

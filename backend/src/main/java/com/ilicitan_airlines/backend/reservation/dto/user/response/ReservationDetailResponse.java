package com.ilicitan_airlines.backend.reservation.dto.user.response;

import com.ilicitan_airlines.backend.information.dto.user.response.TicketResponse;
import com.ilicitan_airlines.backend.payment.dto.user.response.RefundResponse;
import com.ilicitan_airlines.backend.payment.enums.PaymentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Detalle de una reserva con pasajeros, billetes y reembolso si corresponde")
public record ReservationDetailResponse(
        ReservationSummaryResponse reservation,
        PaymentStatus paymentStatus,
        @Schema(description = "Indica si todavía se permite cancelar todos los vuelos de la reserva") boolean cancellable,
        List<ReservationPassengerResponse> passengers,
        List<TicketResponse> tickets,
        @Schema(description = "Reembolso solicitado, si existe") RefundResponse refund
) {}

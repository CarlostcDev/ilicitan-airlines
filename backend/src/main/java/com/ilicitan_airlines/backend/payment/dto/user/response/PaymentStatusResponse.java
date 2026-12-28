package com.ilicitan_airlines.backend.payment.dto.user.response;

import com.ilicitan_airlines.backend.payment.enums.PaymentMethod;
import com.ilicitan_airlines.backend.payment.enums.PaymentStatus;
import com.ilicitan_airlines.backend.reservation.enums.ReservationStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(name = "PaymentStatusResponse", description = "Estado actual del pago y de la reserva")
public record PaymentStatusResponse(
        @Schema(description = "Identificador del pago", example = "73")
        Long paymentId,
        @Schema(description = "Identificador de la reserva", example = "42")
        Long reservationId,
        @Schema(description = "Localizador de seis caracteres", example = "K8N2Q7")
        String bookingReference,
        @Schema(description = "Estado de la reserva", example = "CONFIRMED")
        ReservationStatus reservationStatus,
        @Schema(description = "Estado del pago", example = "COMPLETED")
        PaymentStatus paymentStatus,
        @Schema(description = "Método del pago", example = "CARD")
        PaymentMethod method,
        @Schema(description = "Importe original del pago en EUR", example = "259.98")
        BigDecimal amount,
        @Schema(description = "Fecha y hora límite del proceso de pago en UTC", example = "2027-06-01T10:15:00")
        LocalDateTime checkoutExpiresAtUtc,
        @Schema(description = "Fecha y hora de confirmación del pago en UTC", example = "2027-06-01T10:04:00")
        LocalDateTime paidAtUtc
) {}
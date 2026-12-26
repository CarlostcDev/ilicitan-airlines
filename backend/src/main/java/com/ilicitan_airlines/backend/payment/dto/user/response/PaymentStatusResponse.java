package com.ilicitan_airlines.backend.payment.dto.user.response;

import com.ilicitan_airlines.backend.payment.enums.PaymentMethod;
import com.ilicitan_airlines.backend.payment.enums.PaymentStatus;
import com.ilicitan_airlines.backend.reservation.enums.ReservationStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(name = "PaymentStatusResponse", description = "Estado actual del pago y de la reserva")
public record PaymentStatusResponse(
        Long paymentId,
        Long reservationId,
        String bookingReference,
        ReservationStatus reservationStatus,
        PaymentStatus paymentStatus,
        PaymentMethod method,
        BigDecimal amount,
        LocalDateTime checkoutExpiresAtUtc,
        LocalDateTime paidAtUtc
) {}
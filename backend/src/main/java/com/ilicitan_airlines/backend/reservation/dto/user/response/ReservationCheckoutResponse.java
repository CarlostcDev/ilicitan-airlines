package com.ilicitan_airlines.backend.reservation.dto.user.response;

import com.ilicitan_airlines.backend.reservation.enums.ReservationStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(name = "ReservationCheckoutResponse", description = "Información de la reserva durante el proceso de pago")
public record ReservationCheckoutResponse(
        Long reservationId,
        String bookingReference,
        ReservationStatus status,
        BigDecimal totalAmount,
        String currency,
        LocalDateTime checkoutExpiresAtUtc
) {}
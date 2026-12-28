package com.ilicitan_airlines.backend.reservation.dto.user.response;

import com.ilicitan_airlines.backend.reservation.enums.ReservationStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(name = "ReservationCheckoutResponse", description = "Información de la reserva durante el proceso de pago")
public record ReservationCheckoutResponse(
        @Schema(description = "Identificador de la reserva", example = "42")
        Long reservationId,
        @Schema(description = "Localizador de seis caracteres", example = "K8N2Q7")
        String bookingReference,
        @Schema(description = "Estado de la reserva", example = "PENDING")
        ReservationStatus status,
        @Schema(description = "Importe total de la reserva en EUR", example = "259.98")
        BigDecimal totalAmount,
        @Schema(description = "Fecha y hora límite del pago en UTC", example = "2027-06-01T10:15:00")
        LocalDateTime checkoutExpiresAtUtc
) {}
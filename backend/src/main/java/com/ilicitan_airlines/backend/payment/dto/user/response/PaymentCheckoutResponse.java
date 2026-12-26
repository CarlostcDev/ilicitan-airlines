package com.ilicitan_airlines.backend.payment.dto.user.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(name = "PaymentCheckoutResponse", description = "Información de la sesión de pago")
public record PaymentCheckoutResponse(
        Long paymentId,
        String checkoutUrl,
        LocalDateTime checkoutExpiresAtUtc
) {}
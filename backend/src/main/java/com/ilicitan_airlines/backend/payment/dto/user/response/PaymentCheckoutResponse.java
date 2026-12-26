package com.ilicitan_airlines.backend.payment.dto.user.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(name = "PaymentCheckoutResponse", description = "Información del pago nativo")
public record PaymentCheckoutResponse(
        Long paymentId,
        String clientSecret,
        LocalDateTime checkoutExpiresAtUtc
) {
    @Override
    public String toString() {
        return "PaymentCheckoutResponse[paymentId=" + paymentId + ", checkoutExpiresAtUtc=" + checkoutExpiresAtUtc + "]";
    }
}

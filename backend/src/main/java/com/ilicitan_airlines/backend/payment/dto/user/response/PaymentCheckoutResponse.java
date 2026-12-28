package com.ilicitan_airlines.backend.payment.dto.user.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(name = "PaymentCheckoutResponse", description = "Información del pago nativo")
public record PaymentCheckoutResponse(
        @Schema(description = "Identificador del pago", example = "73")
        Long paymentId,
        @Schema(description = "Credencial de Stripe Test para completar el pago en el cliente")
        String clientSecret,
        @Schema(description = "Fecha y hora límite de pago en UTC", example = "2027-06-01T10:15:00")
        LocalDateTime checkoutExpiresAtUtc
) {
    @Override
    public String toString() {
        return "PaymentCheckoutResponse[paymentId=" + paymentId + ", checkoutExpiresAtUtc=" + checkoutExpiresAtUtc + "]";
    }
}

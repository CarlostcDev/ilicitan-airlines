package com.ilicitan_airlines.backend.payment.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(name = "CreatePaymentCheckoutRequest", description = "Datos necesarios para iniciar el pago de una reserva")
public record CreatePaymentCheckoutRequest(
        @NotNull @Positive Long reservationId,
        @Schema(accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9_-]{43}$") String checkoutToken
) {}
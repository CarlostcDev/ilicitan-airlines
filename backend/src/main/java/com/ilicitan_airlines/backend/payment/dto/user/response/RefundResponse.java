package com.ilicitan_airlines.backend.payment.dto.user.response;

import com.ilicitan_airlines.backend.payment.enums.RefundStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Reembolso total o parcial de una reserva cancelada")
public record RefundResponse(
        @Schema(description = "Identificador del reembolso", example = "9") Long id,
        @Schema(description = "Importe a reembolsar en EUR", example = "269.98") BigDecimal amount,
        @Schema(description = "Estado del reembolso; SIMULATED indica un pago de datos de demostración", example = "PENDING") RefundStatus status
) {}

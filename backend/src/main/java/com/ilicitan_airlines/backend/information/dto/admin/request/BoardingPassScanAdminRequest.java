package com.ilicitan_airlines.backend.information.dto.admin.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Código QR leído por un operario durante el embarque")
public record BoardingPassScanAdminRequest(
        @Schema(description = "Identificador del vuelo en embarque", example = "261") @NotNull @Positive Long flightId,
        @Schema(description = "Contenido BCBP exacto capturado, incluidos espacios") @NotBlank @Size(min = 60, max = 255) String qrPayload
) {}

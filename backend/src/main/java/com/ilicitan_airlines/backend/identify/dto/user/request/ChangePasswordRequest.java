package com.ilicitan_airlines.backend.identify.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(name = "ChangePasswordRequest", description = "Solicitud de cambio de contraseña de una cuenta autenticada")
public record ChangePasswordRequest(
        @Schema(description = "Contraseña actual de la cuenta", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotEmpty @Size(max = 128) String currentPassword,

        @Schema(description = "Nueva contraseña de la cuenta", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotNull @Size(min = 15, max = 128) String newPassword
) {}
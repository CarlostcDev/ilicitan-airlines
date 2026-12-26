package com.ilicitan_airlines.backend.identify.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(name = "SetPasswordRequest", description = "Solicitud de creación de una contraseña local")
public record SetPasswordRequest(
        @Schema(description = "Token de identidad emitido por Google", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank @Size(max = 8192) String idToken,

        @Schema(description = "Nueva contraseña de la cuenta", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotNull @Size(min = 15, max = 128) String newPassword
) {}
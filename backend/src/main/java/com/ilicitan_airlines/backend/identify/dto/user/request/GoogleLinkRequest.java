package com.ilicitan_airlines.backend.identify.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(name = "GoogleLinkRequest", description = "Solicitud de vinculación de Google con una cuenta existente")
public record GoogleLinkRequest(
        @Schema(description = "Token de identidad emitido por Google", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank @Size(max = 8192) String idToken,

        @Schema(description = "Contraseña actual de la cuenta existente", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotEmpty @Size(max = 128) String password
) {}
package com.ilicitan_airlines.backend.identify.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(name = "GoogleLoginRequest", description = "Solicitud de autenticación mediante Google")
public record GoogleLoginRequest(
        @Schema(description = "Token de identidad emitido por Google", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank @Size(max = 8192) String idToken
) {}
package com.ilicitan_airlines.backend.identify.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(name = "RefreshTokenRequest", description = "Token para renovar o cerrar una sesión")
public record RefreshTokenRequest(
        @Schema(description = "Refresh token de la sesión", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank @Size(max = 512) String refreshToken
) {}
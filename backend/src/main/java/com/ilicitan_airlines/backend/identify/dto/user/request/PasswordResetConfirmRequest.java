package com.ilicitan_airlines.backend.identify.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(name = "PasswordResetConfirmRequest", description = "Confirmación de recuperación de contraseña")
public record PasswordResetConfirmRequest(
        @Schema(description = "Token de recuperación de contraseña", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9_-]{43}$") String token,

        @Schema(description = "Nueva contraseña de la cuenta", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotNull @Size(min = 15, max = 128) String newPassword
) {}
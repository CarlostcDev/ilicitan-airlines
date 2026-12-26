package com.ilicitan_airlines.backend.identify.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(name = "PasswordResetConfirmRequest", description = "Confirmación de recuperación de contraseña")
public record PasswordResetConfirmRequest(
        @Schema(description = "Correo electrónico asociado a la cuenta")
        @NotBlank @Email @Size(max = 255) String email,

        @Schema(description = "Código de recuperación de contraseña", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank @Pattern(regexp = "^[0-9]{6}$") String verificationCode,

        @Schema(description = "Nueva contraseña de la cuenta", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotNull @Size(min = 15, max = 128) String newPassword
) {}
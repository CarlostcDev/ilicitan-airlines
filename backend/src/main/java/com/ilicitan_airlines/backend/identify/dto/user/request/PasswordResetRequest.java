package com.ilicitan_airlines.backend.identify.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(name = "PasswordResetRequest", description = "Solicitud de recuperación de contraseña")
public record PasswordResetRequest(
        @Schema(description = "Correo electrónico asociado a la cuenta", example = "user@example.com")
        @NotBlank @Email @Size(max = 255) String email
) {}
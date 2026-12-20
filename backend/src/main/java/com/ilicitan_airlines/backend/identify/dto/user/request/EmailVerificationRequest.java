package com.ilicitan_airlines.backend.identify.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(name = "EmailVerificationRequest", description = "Solicitud de verificación del correo electrónico")
public record EmailVerificationRequest(
        @Schema(description = "Correo electrónico que se desea verificar", example = "user@example.com")
        @NotBlank @Email @Size(max = 255) String email
) {}
package com.ilicitan_airlines.backend.identify.dto.user.request;

import com.ilicitan_airlines.backend.identify.enums.AuthSessionClientType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(name = "LoginRequest", description = "Credenciales para iniciar sesión")
public record LoginRequest(
        @Schema(description = "Correo electrónico", example = "usuario@example.com")
        @NotBlank @Email @Size(max = 255) String email,

        @Schema(description = "Contraseña de la cuenta", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotEmpty @Size(max = 128) String password,

        @Schema(description = "Tipo de aplicación cliente", example = "MOBILE")
        @NotNull AuthSessionClientType clientType
) {}
package com.ilicitan_airlines.backend.identify.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(name = "RegisterRequest", description = "Datos para registrar una cuenta")
public record RegisterRequest(
        @Schema(description = "Nombre del usuario", example = "Carlos")
        @NotBlank @Size(max = 50) String firstName,

        @Schema(description = "Apellidos del usuario", example = "Tormo Castaño")
        @NotBlank @Size(max = 100) String lastName,

        @Schema(description = "Correo electrónico", example = "usuario@example.com")
        @NotBlank @Email @Size(max = 255) String email,

        @Schema(description = "Número de teléfono")
        @Pattern(regexp = "^\\+?[0-9 ()-]{7,30}$") String phone,

        @Schema(description = "Contraseña de la cuenta", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotNull @Size(min = 15, max = 128) String password
) {}
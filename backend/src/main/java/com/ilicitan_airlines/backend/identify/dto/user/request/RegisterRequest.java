package com.ilicitan_airlines.backend.identify.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(name = "RegisterRequest", description = "Datos para registrar una cuenta con correo verificado")
public record RegisterRequest(
        @Schema(description = "Nombre del usuario", example = "John")
        @NotBlank @Size(max = 50) String firstName,

        @Schema(description = "Apellidos del usuario", example = "Doe")
        @NotBlank @Size(max = 100) String lastName,

        @Schema(description = "Correo electrónico del usuario", example = "john@example.com")
        @NotBlank @Email @Size(max = 255) String email,

        @Schema(description = "Código de verificación del correo electrónico", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank @Pattern(regexp = "^[0-9]{6}$") String verificationCode,

        @Schema(description = "Número de teléfono", example = "+34612345678")
        @Pattern(regexp = "^\\+?[0-9 ()-]{7,30}$") String phone,

        @Schema(description = "Contraseña de la cuenta", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotNull @Size(min = 15, max = 128) String password
) {}
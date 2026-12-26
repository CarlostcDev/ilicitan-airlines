package com.ilicitan_airlines.backend.identify.dto.user.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "UserAccountResponse", description = "Información de la cuenta del usuario autenticado")
public record UserAccountResponse(
        @Schema(description = "Identificador único del usuario", example = "1")
        Long id,

        @Schema(description = "Nombre del usuario", example = "John")
        String firstName,

        @Schema(description = "Apellidos del usuario", example = "Doe")
        String lastName,

        @Schema(description = "Correo electrónico del usuario", example = "carlos@example.com")
        String email,

        @Schema(description = "Número de teléfono del usuario", example = "+34612345678")
        String phone,

        @Schema(description = "URL de la fotografía de perfil", example = "https://ilicitan-airlines.com/assets/default-avatar.png")
        String profilePhotoUrl,

        @Schema(description = "Código del rol asignado al usuario", example = "USER", allowableValues = {"USER", "USER_ADMIN", "FLIGHT_ADMIN", "SUPER_ADMIN"})
        String role,

        @Schema(description = "Indica si el usuario dispone de una contraseña local", example = "true")
        boolean hasPassword
) {}
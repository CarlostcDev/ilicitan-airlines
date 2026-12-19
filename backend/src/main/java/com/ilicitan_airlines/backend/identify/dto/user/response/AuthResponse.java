package com.ilicitan_airlines.backend.identify.dto.user.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AuthResponse", description = "Información de una sesión autenticada")
public record AuthResponse(
        @Schema(description = "Token de acceso JWT")
        String accessToken,

        @Schema(description = "Token de renovación para aplicaciones nativas")
        String refreshToken,

        @Schema(description = "Tipo de token", example = "Bearer")
        String tokenType,

        @Schema(description = "Duración restante del access token en segundos", example = "900")
        long expiresIn,

        @Schema(description = "Duración restante del refresh token en segundos", example = "2592000")
        long refreshExpiresIn
) {}
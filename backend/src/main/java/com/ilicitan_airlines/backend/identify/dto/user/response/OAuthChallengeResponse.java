package com.ilicitan_airlines.backend.identify.dto.user.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "OAuthChallengeResponse", description = "Desafío de autenticación mediante un proveedor externo")
public record OAuthChallengeResponse(
        @Schema(description = "Nonce de autenticación de un solo uso")
        String nonce,

        @Schema(description = "Duración del nonce en segundos", example = "300")
        long expiresIn
) {}
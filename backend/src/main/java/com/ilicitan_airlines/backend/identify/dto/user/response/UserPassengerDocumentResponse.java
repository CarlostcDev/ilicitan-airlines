package com.ilicitan_airlines.backend.identify.dto.user.response;

import com.ilicitan_airlines.backend.global.enums.DocumentType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "UserPassengerDocumentResponse", description = "Información resumida de un documento de viaje")
public record UserPassengerDocumentResponse(
        @Schema(description = "Identificador del documento", example = "42")
        Long id,
        @Schema(description = "Tipo de documento", example = "PASSPORT")
        DocumentType documentType,
        @Schema(description = "Número del documento ocultando sus primeros caracteres", example = "*****2345")
        String maskedDocumentNumber,
        @Schema(description = "Código ISO 3166-1 alfa-2 del país emisor", example = "ES")
        String issuingCountry,
        @Schema(description = "Fecha de caducidad", example = "2031-06-15")
        LocalDate documentExpiryDate
) {}
package com.ilicitan_airlines.backend.identify.dto.user.response;

import com.ilicitan_airlines.backend.global.enums.DocumentType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "UserPassengerDocumentDetailsResponse", description = "Información completa de un documento de viaje")
public record UserPassengerDocumentDetailsResponse(
        @Schema(description = "Identificador del documento", example = "42")
        Long id,
        @Schema(description = "Tipo de documento", example = "PASSPORT")
        DocumentType documentType,
        @Schema(description = "Número completo del documento; acceso restringido", example = "DEMO12345")
        String documentNumber,
        @Schema(description = "Código ISO 3166-1 alfa-2 del país emisor", example = "ES")
        String issuingCountry,
        @Schema(description = "Fecha de caducidad", example = "2031-06-15")
        LocalDate documentExpiryDate
) {}
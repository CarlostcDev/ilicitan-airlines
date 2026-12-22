package com.ilicitan_airlines.backend.identify.dto.user.response;

import com.ilicitan_airlines.backend.global.enums.DocumentType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "UserPassengerDocumentResponse", description = "Información resumida de un documento de viaje")
public record UserPassengerDocumentResponse(
        Long id,
        DocumentType documentType,
        String maskedDocumentNumber,
        String issuingCountry,
        LocalDate documentExpiryDate
) {}
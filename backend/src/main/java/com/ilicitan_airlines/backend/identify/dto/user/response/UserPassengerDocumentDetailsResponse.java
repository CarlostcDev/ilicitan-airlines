package com.ilicitan_airlines.backend.identify.dto.user.response;

import com.ilicitan_airlines.backend.global.enums.DocumentType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "UserPassengerDocumentDetailsResponse", description = "Información completa de un documento de viaje")
public record UserPassengerDocumentDetailsResponse(
        Long id,
        DocumentType documentType,
        String documentNumber,
        String issuingCountry,
        LocalDate documentExpiryDate
) {}
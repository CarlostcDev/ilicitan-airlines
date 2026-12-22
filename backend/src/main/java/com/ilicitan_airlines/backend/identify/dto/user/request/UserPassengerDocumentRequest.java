package com.ilicitan_airlines.backend.identify.dto.user.request;

import com.ilicitan_airlines.backend.global.enums.DocumentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Schema(name = "UserPassengerDocumentRequest", description = "Datos de un documento de viaje")
public record UserPassengerDocumentRequest(
        @NotNull DocumentType documentType,
        @Schema(accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank @Size(max = 50) String documentNumber,
        @NotBlank @Pattern(regexp = "[A-Z]{2}") String issuingCountry,
        LocalDate documentExpiryDate
) {}
package com.ilicitan_airlines.backend.identify.dto.user.request;

import com.ilicitan_airlines.backend.global.enums.DocumentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Schema(name = "UserPassengerDocumentRequest", description = "Datos de un documento de viaje")
public record UserPassengerDocumentRequest(
        @Schema(description = "Tipo de documento de viaje", example = "PASSPORT")
        @NotNull DocumentType documentType,
        @Schema(description = "Número del documento de viaje", example = "DEMO12345", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank @Size(max = 50) String documentNumber,
        @Schema(description = "Código ISO 3166-1 alfa-2 del país emisor", example = "ES")
        @NotBlank @Pattern(regexp = "[A-Z]{2}") String issuingCountry,
        @Schema(description = "Fecha de caducidad del documento", example = "2031-06-15")
        LocalDate documentExpiryDate
) {}
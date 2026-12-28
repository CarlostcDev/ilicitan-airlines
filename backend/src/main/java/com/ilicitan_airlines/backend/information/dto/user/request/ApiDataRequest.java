package com.ilicitan_airlines.backend.information.dto.user.request;

import com.ilicitan_airlines.backend.global.enums.DocumentType;
import com.ilicitan_airlines.backend.global.enums.Gender;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Schema(description = "Información anticipada de pasajero para un vuelo concreto")
public record ApiDataRequest(
        @Schema(description = "Tipo de documento de viaje", example = "PASSPORT") @NotNull DocumentType documentType,
        @Schema(description = "Número de documento", example = "XTEST1234", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank @Size(max = 50) String documentNumber,
        @Schema(description = "País de expedición ISO 3166-1 alfa-2", example = "ES") @NotBlank @Pattern(regexp = "[A-Z]{2}") String issuingCountry,
        @Schema(description = "Nacionalidad ISO 3166-1 alfa-2", example = "ES") @NotBlank @Pattern(regexp = "[A-Z]{2}") String nationalityCountry,
        @Schema(description = "Fecha de caducidad del documento", example = "2032-05-01") @NotNull LocalDate documentExpiryDate,
        @Schema(description = "Fecha de nacimiento del pasajero", example = "1998-06-20") @NotNull @PastOrPresent LocalDate birthDate,
        @Schema(description = "Género declarado") @NotNull Gender gender
) {}

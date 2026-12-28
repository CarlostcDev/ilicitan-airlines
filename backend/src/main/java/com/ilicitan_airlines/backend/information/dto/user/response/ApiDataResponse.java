package com.ilicitan_airlines.backend.information.dto.user.response;

import com.ilicitan_airlines.backend.global.enums.DocumentType;
import com.ilicitan_airlines.backend.global.enums.Gender;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "Información anticipada del pasajero por billete; contiene datos confidenciales")
public record ApiDataResponse(
        @Schema(description = "Identificador del billete", example = "112") Long ticketId,
        @Schema(description = "Tipo de documento", example = "PASSPORT") DocumentType documentType,
        @Schema(description = "Número de documento", example = "XTEST1234") String documentNumber,
        @Schema(description = "País de expedición ISO 3166-1 alfa-2", example = "ES") String issuingCountry,
        @Schema(description = "Nacionalidad ISO 3166-1 alfa-2", example = "ES") String nationalityCountry,
        @Schema(description = "Caducidad del documento", example = "2032-05-01") LocalDate documentExpiryDate,
        @Schema(description = "Fecha de nacimiento", example = "1998-06-20") LocalDate birthDate,
        Gender gender,
        @Schema(description = "Permite editar los datos antes del check-in") boolean editable
) {}

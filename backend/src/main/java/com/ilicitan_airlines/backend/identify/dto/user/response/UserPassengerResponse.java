package com.ilicitan_airlines.backend.identify.dto.user.response;

import com.ilicitan_airlines.backend.global.enums.Gender;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "UserPassengerResponse", description = "Información de un pasajero guardado")
public record UserPassengerResponse(
        @Schema(description = "Identificador del pasajero guardado", example = "28")
        Long id,
        @Schema(description = "Nombre o nombres del pasajero", example = "Lucía")
        String firstName,
        @Schema(description = "Apellidos del pasajero", example = "Martín Vega")
        String lastName,
        @Schema(description = "Fecha de nacimiento", example = "1999-02-14")
        LocalDate birthDate,
        @Schema(description = "Género declarado", example = "FEMALE")
        Gender gender,
        @Schema(description = "Código ISO 3166-1 alfa-2 de nacionalidad", example = "ES")
        String nationalityCountry,
        @Schema(description = "Indica si el pasajero representa al titular de la cuenta", example = "false")
        boolean self
) {}
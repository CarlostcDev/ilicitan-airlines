package com.ilicitan_airlines.backend.identify.dto.user.request;

import com.ilicitan_airlines.backend.global.enums.Gender;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Schema(name = "UserPassengerRequest", description = "Datos de un pasajero guardado")
public record UserPassengerRequest(
        @Schema(description = "Nombre o nombres del pasajero", example = "Lucía")
        @NotBlank @Size(max = 50) String firstName,
        @Schema(description = "Apellidos del pasajero", example = "Martín Vega")
        @NotBlank @Size(max = 100) String lastName,
        @Schema(description = "Fecha de nacimiento", example = "1999-02-14")
        @PastOrPresent LocalDate birthDate,
        @Schema(description = "Género declarado", example = "FEMALE")
        Gender gender,
        @Schema(description = "Código ISO 3166-1 alfa-2 de nacionalidad", example = "ES")
        @Pattern(regexp = "[A-Z]{2}") String nationalityCountry,
        @Schema(description = "Indica si el pasajero representa al titular de la cuenta", example = "false")
        boolean self
) {}
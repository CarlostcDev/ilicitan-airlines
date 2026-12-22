package com.ilicitan_airlines.backend.identify.dto.user.request;

import com.ilicitan_airlines.backend.global.enums.Gender;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Schema(name = "UserPassengerRequest", description = "Datos de un pasajero guardado")
public record UserPassengerRequest(
        @NotBlank @Size(max = 50) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @PastOrPresent LocalDate birthDate,
        Gender gender,
        @Pattern(regexp = "[A-Z]{2}") String nationalityCountry,
        boolean self
) {}
package com.ilicitan_airlines.backend.flight.dto.user.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record GlobalFlightSearchRequest(
        @NotBlank
        @Pattern(regexp = "^[A-Z]{3}$")
        String originIata,
        @NotNull
        @FutureOrPresent
        LocalDate
        departureDate,
        @FutureOrPresent
        LocalDate
        returnDate,
        @NotNull
        @Min(1)
        @Max(8)
        Integer passengers,
        @NotBlank
        @Size(max = 30)
        @Pattern(regexp = "^[A-Z][A-Z0-9_]*$")
        String cabinClass
) {
    public GlobalFlightSearchRequest {
        if (passengers == null) passengers = 1;
        if (cabinClass == null) cabinClass = "ECONOMY";
    }
}
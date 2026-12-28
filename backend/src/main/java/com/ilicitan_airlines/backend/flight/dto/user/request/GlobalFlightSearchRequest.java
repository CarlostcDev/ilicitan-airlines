package com.ilicitan_airlines.backend.flight.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Schema(description = "Parámetros de búsqueda de destinos")
public record GlobalFlightSearchRequest(
        @NotBlank
        @Pattern(regexp = "^[A-Z]{3}$")
        @Schema(description = "Código IATA del aeropuerto de salida (tres letras)", example = "MAD")
        String originIata,
        @NotNull
        @FutureOrPresent
        @Schema(description = "Fecha local de salida", example = "2027-06-15")
        LocalDate departureDate,
        @FutureOrPresent
        @Schema(description = "Fecha local de vuelta; omitir para solo ida", example = "2027-06-20")
        LocalDate returnDate,
        @NotNull
        @Min(1)
        @Max(8)
        @Schema(description = "Número total de pasajeros (de 1 a 8)", example = "2")
        Integer passengers,
        @NotBlank
        @Size(max = 30)
        @Pattern(regexp = "^[A-Z][A-Z0-9_]*$")
        @Schema(description = "Código de la clase de cabina", example = "ECONOMY")
        String cabinClass
) {
    public GlobalFlightSearchRequest {
        if (passengers == null) passengers = 1;
        if (cabinClass == null) cabinClass = "ECONOMY";
    }
}
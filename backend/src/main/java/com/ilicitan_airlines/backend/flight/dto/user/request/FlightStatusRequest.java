package com.ilicitan_airlines.backend.flight.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Schema(name = "FlightStatusRequest", description = "Datos necesarios para consultar el estado de un vuelo")
public record FlightStatusRequest(
        @Schema(description = "Código IATA del vuelo", example = "IL123", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Pattern(regexp = "^IL(?!000$)(?:[0-9]{3}|[1-9][0-9]{3})$") String flightIata,

        @Schema(description = "Fecha local de salida del vuelo", example = "2027-06-02", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate departureDate
) {}
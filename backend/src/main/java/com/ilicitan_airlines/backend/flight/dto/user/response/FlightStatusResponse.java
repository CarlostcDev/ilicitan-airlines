package com.ilicitan_airlines.backend.flight.dto.user.response;

import com.ilicitan_airlines.backend.flight.enums.FlightStatus;
import com.ilicitan_airlines.backend.location.dto.user.response.AirportUserResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

@Schema(name = "FlightStatusResponse", description = "Información del estado y recorrido de un vuelo")
public record FlightStatusResponse(
        @Schema(description = "Código IATA del vuelo", example = "IL123")
        String flightIata,

        @Schema(description = "Modelo de la aeronave", example = "Airbus A350")
        String aircraftModel,

        @Schema(description = "Fecha y hora de salida en UTC")
        OffsetDateTime departureTimeUtc,

        @Schema(description = "Fecha y hora de llegada en UTC")
        OffsetDateTime arrivalTimeUtc,

        @Schema(description = "Zona horaria del aeropuerto de origen")
        String originTimezone,

        @Schema(description = "Zona horaria del aeropuerto de destino")
        String destinationTimezone,

        @Schema(description = "Información del aeropuerto de origen")
        AirportUserResponse originAirport,

        @Schema(description = "Información del aeropuerto de destino")
        AirportUserResponse destinationAirport,

        @Schema(description = "Duración total o tiempo restante, según el estado, en minutos", example = "485")
        Long durationMinutes,

        @Schema(description = "Estado actual del vuelo")
        FlightStatus status
) {}
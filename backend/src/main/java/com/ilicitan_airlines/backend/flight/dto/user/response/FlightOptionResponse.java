package com.ilicitan_airlines.backend.flight.dto.user.response;

import com.ilicitan_airlines.backend.flight.enums.FlightStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

@Schema(name = "FlightOptionResponse", description = "Información de un vuelo disponible y sus tarifas")
public record FlightOptionResponse(
        @Schema(description = "Identificador único del vuelo", example = "1")
        Long id,

        @Schema(description = "Código identificador del vuelo", example = "IL102")
        String flightNumber,

        @Schema(description = "Código IATA del aeropuerto de origen", example = "ALC")
        String originIata,

        @Schema(description = "Código IATA del aeropuerto de destino", example = "NRT")
        String destinationIata,

        @Schema(description = "Fecha y hora local programada de salida", example = "2027-06-15T10:30:00")
        LocalDateTime departureTime,

        @Schema(description = "Fecha y hora local programada de llegada", example = "2027-06-16T08:45:00")
        LocalDateTime arrivalTime,

        @Schema(description = "Fecha y hora local estimada de salida")
        LocalDateTime estimatedDepartureTime,

        @Schema(description = "Fecha y hora local estimada de llegada")
        LocalDateTime estimatedArrivalTime,

        @Schema(description = "Duración programada del vuelo en minutos", example = "780")
        Long durationMinutes,

        @Schema(description = "Estado actual del vuelo", example = "SCHEDULED")
        FlightStatus status,

        @Schema(description = "Modelo de la aeronave", example = "Airbus A320")
        String aircraftModel,

        @Schema(description = "Lista de tarifas disponibles para el vuelo")
        List<FlightFareOptionResponse> fares
) {}
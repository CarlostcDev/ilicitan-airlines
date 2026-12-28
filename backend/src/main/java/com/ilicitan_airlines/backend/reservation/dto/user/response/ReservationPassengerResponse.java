package com.ilicitan_airlines.backend.reservation.dto.user.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Pasajero de una reserva; los datos de viaje se consultan por billete")
public record ReservationPassengerResponse(
        @Schema(description = "Identificador del pasajero de la reserva", example = "12") Long id,
        @Schema(description = "Orden del pasajero", example = "1") Byte passengerNumber,
        @Schema(description = "Nombre", example = "Alex") String firstName,
        @Schema(description = "Apellidos", example = "Martin Vega") String lastName
) {}

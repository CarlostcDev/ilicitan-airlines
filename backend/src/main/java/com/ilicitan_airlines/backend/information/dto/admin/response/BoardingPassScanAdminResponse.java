package com.ilicitan_airlines.backend.information.dto.admin.response;

import com.ilicitan_airlines.backend.information.enums.TicketStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resultado del registro de embarque de un billete")
public record BoardingPassScanAdminResponse(
        @Schema(description = "Identificador del billete", example = "112") Long ticketId,
        @Schema(description = "Nombre del pasajero", example = "Alex Martin Vega") String passengerName,
        @Schema(description = "Asiento asignado", example = "14A") String seatNumber,
        @Schema(description = "Estado del billete tras el escaneo", example = "BOARDED") TicketStatus status
) {}

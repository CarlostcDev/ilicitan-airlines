package com.ilicitan_airlines.backend.information.dto.user.response;

import com.ilicitan_airlines.backend.information.enums.TicketStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

@Schema(description = "Tarjeta de embarque individual; el frontend debe codificar qrPayload como QR sin modificar los espacios")
public record BoardingPassResponse(
        @Schema(description = "Identificador de la tarjeta", example = "17") Long id,
        @Schema(description = "Identificador del billete", example = "112") Long ticketId,
        @Schema(description = "Nombre del pasajero", example = "Alex Martin Vega") String passengerName,
        @Schema(description = "Localizador", example = "Q7K9MP") String bookingReference,
        @Schema(description = "Identificador del vuelo", example = "261") Long flightId,
        @Schema(description = "Número de vuelo", example = "IL321") String flightNumber,
        @Schema(description = "Aeropuerto de origen", example = "MAD") String originIata,
        @Schema(description = "Aeropuerto de destino", example = "ALC") String destinationIata,
        @Schema(description = "Salida programada UTC") OffsetDateTime departureUtc,
        @Schema(description = "Clase de cabina", example = "ECONOMY") String cabinClassCode,
        @Schema(description = "Asiento asignado", example = "14A") String seatNumber,
        @Schema(description = "Contenido de la tarjeta BCBP; conservar exactamente espacios y caracteres") String qrPayload,
        @Schema(description = "Terminal, si está asignada", example = "T4S") String terminal,
        @Schema(description = "Puerta, si está asignada", example = "A12") String gate,
        @Schema(description = "Grupo de embarque, si está asignado", example = "1") String boardingGroup,
        @Schema(description = "Zona de embarque, si está asignada", example = "1") String boardingZone,
        @Schema(description = "Estado del billete; BOARDED indica que la tarjeta ya fue utilizada") TicketStatus status,
        @Schema(description = "Fecha de emisión en UTC") OffsetDateTime issuedAtUtc
) {}

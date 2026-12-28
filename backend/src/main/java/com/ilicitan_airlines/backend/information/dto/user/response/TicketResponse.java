package com.ilicitan_airlines.backend.information.dto.user.response;

import com.ilicitan_airlines.backend.information.enums.TicketStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Billete de un pasajero para un segmento de la reserva")
public record TicketResponse(
        @Schema(description = "Identificador interno del billete", example = "112") Long id,
        @Schema(description = "Identificador del trayecto reservado", example = "74") Long reservationFlightId,
        @Schema(description = "Identificador del pasajero de la reserva", example = "12") Long passengerId,
        @Schema(description = "Número de billete electrónico", example = "1234567890123") String ticketNumber,
        TicketStatus status,
        @Schema(description = "Asiento asignado, si existe", example = "14A") String seatNumber,
        @Schema(description = "Precio del billete, incluido suplemento comercial", example = "229.99") BigDecimal baseFare,
        @Schema(description = "Impuestos en EUR", example = "0.00") BigDecimal taxes,
        @Schema(description = "Precio histórico de selección de asiento", example = "0.00") BigDecimal seatSelectionPrice,
        @Schema(description = "Equipaje contratado") List<BookedBaggageResponse> baggages
) {}

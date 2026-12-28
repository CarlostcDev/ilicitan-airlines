package com.ilicitan_airlines.backend.reservation.dto.user.response;

import com.ilicitan_airlines.backend.flight.enums.FlightStatus;
import com.ilicitan_airlines.backend.reservation.enums.ReservationFlightStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Schema(description = "Trayecto contratado dentro de una reserva")
public record ReservationFlightResponse(
        @Schema(description = "Identificador del segmento reservado", example = "74") Long id,
        @Schema(description = "Orden del segmento", example = "1") Byte segmentNumber,
        @Schema(description = "Estado del segmento contratado") ReservationFlightStatus status,
        @Schema(description = "Identificador del vuelo operativo", example = "261") Long flightId,
        @Schema(description = "Número de vuelo", example = "IL321") String flightNumber,
        @Schema(description = "Aeropuerto de origen", example = "MAD") String originIata,
        @Schema(description = "Aeropuerto de destino", example = "ALC") String destinationIata,
        @Schema(description = "Zona horaria del origen", example = "Europe/Madrid") String originTimezone,
        @Schema(description = "Zona horaria del destino", example = "Europe/Madrid") String destinationTimezone,
        @Schema(description = "Salida programada en UTC", example = "2027-06-15T08:30:00Z") OffsetDateTime scheduledDepartureUtc,
        @Schema(description = "Llegada programada en UTC", example = "2027-06-15T09:45:00Z") OffsetDateTime scheduledArrivalUtc,
        @Schema(description = "Salida estimada en UTC, si existe") OffsetDateTime estimatedDepartureUtc,
        @Schema(description = "Llegada estimada en UTC, si existe") OffsetDateTime estimatedArrivalUtc,
        @Schema(description = "Estado operativo del vuelo") FlightStatus flightStatus,
        @Schema(description = "Clase de cabina contratada", example = "ECONOMY") String cabinClassCode,
        @Schema(description = "Tarifa comercial contratada", example = "PLUS") String commercialFareCode,
        @Schema(description = "Condiciones comerciales de reembolso") Boolean refundable,
        @Schema(description = "Condiciones comerciales de cambio") Boolean changeable,
        @Schema(description = "Starlink incluido en este avión") Boolean starlink,
        @Schema(description = "Selección de asiento incluida") Boolean freeSeatSelection,
        @Schema(description = "Comida incluida") Boolean freeMeal,
        @Schema(description = "Peso de la mochila básica gratuita, en kilogramos") BigDecimal baggageAllowance,
        @Schema(description = "Importe total del segmento en EUR", example = "269.98") BigDecimal priceAmount,
        @Schema(description = "Apertura del check-in en UTC") OffsetDateTime checkinOpensAtUtc,
        @Schema(description = "Cierre del check-in en UTC") OffsetDateTime checkinClosesAtUtc,
        @Schema(description = "Indica si todos los pasajeros han realizado el check-in") Boolean checkedIn
) {}

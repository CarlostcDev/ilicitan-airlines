package com.ilicitan_airlines.backend.information.dto.user.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import java.util.List;

@Schema(description = "Estado del check-in conjunto del vuelo reservado y tarjetas individuales")
public record CheckinResponse(
        @Schema(description = "Identificador del trayecto reservado", example = "74") Long reservationFlightId,
        @Schema(description = "Apertura del check-in en UTC") OffsetDateTime opensAtUtc,
        @Schema(description = "Cierre del check-in en UTC") OffsetDateTime closesAtUtc,
        @Schema(description = "Indica si el check-in puede iniciarse ahora") boolean available,
        @Schema(description = "Indica si se ha realizado el check-in de todos los pasajeros") boolean completed,
        List<BoardingPassResponse> boardingPasses
) {}

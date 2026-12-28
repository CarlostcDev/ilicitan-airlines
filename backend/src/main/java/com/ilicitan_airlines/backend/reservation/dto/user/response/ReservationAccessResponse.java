package com.ilicitan_airlines.backend.reservation.dto.user.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Credencial temporal de acceso a una reserva añadida manualmente")
public record ReservationAccessResponse(
        @Schema(description = "Identificador interno de la reserva", example = "51") Long reservationId,
        @Schema(description = "Token limitado a esta reserva; enviar en X-Reservation-Token") String accessToken,
        @Schema(description = "Fecha de caducidad; se puede obtener otro token verificando nuevamente el nombre y localizador") Instant expiresAt
) {}

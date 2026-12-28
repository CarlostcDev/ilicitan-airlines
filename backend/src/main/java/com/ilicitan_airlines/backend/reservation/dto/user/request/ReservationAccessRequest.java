package com.ilicitan_airlines.backend.reservation.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Acreditación de acceso a una reserva mediante su localizador y un pasajero")
public record ReservationAccessRequest(
        @Schema(description = "Localizador de seis caracteres", example = "Q7K9MP")
        @NotBlank @Pattern(regexp = "[A-Za-z0-9]{6}") String bookingReference,
        @Schema(description = "Nombre completo de un pasajero, en formato APELLIDOS, NOMBRE", example = "MARTIN VEGA, ALEX", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank @Size(max = 160) String passengerName
) {}

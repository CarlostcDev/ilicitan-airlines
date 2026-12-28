package com.ilicitan_airlines.backend.reservation.dto.user.request;

import com.ilicitan_airlines.backend.global.enums.DocumentType;
import com.ilicitan_airlines.backend.global.enums.Gender;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

@Schema(name = "CreateReservationRequest", description = "Datos necesarios para crear una reserva pendiente de pago")
public record CreateReservationRequest(
        @Schema(description = "Credencial privada del proceso de compra generada por el cliente", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9_-]{43}$") String checkoutToken,
        @Schema(description = "Correo de contacto obligatorio para invitados; en cuentas se usa el correo verificado", example = "alex@example.com")
        @Email @Size(max = 255) String contactEmail,
        @Schema(description = "Teléfono opcional de contacto")
        @Pattern(regexp = "^\\+?[0-9 ()-]{7,30}$") String contactPhone,
        @NotNull @Min(1) @Max(8) Integer adultPassengers,
        @Schema(description = "Número de pasajeros menores de 13 años")
        @NotNull @Min(0) @Max(7) Integer minorPassengers,
        @NotEmpty @Size(max = 8) List<@NotNull @Valid Passenger> passengers,
        @Schema(description = "Uno o dos trayectos en orden cronológico")
        @NotEmpty @Size(max = 2) List<@NotNull @Valid Segment> segments
) {
    public record Passenger(
            @Schema(description = "Número del pasajero dentro de la reserva (1 a 8)")
            @NotNull @Min(1) @Max(8) Integer passengerNumber,
            @NotBlank @Size(max = 50) String firstName,
            @Schema(description = "Apellidos según documento de viaje")
            @NotBlank @Size(max = 100) String lastName,
            @NotNull @PastOrPresent LocalDate birthDate,
            @Schema(description = "Género declarado")
            @NotNull Gender gender,
            @NotBlank @Pattern(regexp = "[A-Z]{2}") String nationalityCountry,
            @Schema(description = "Tipo de documento de viaje")
            @NotNull DocumentType documentType,
            @Schema(description = "Número del documento de viaje", accessMode = Schema.AccessMode.WRITE_ONLY)
            @NotBlank @Size(max = 50) String documentNumber,
            @Schema(description = "Código ISO 3166-1 alfa-2 del país emisor")
            @NotBlank @Pattern(regexp = "[A-Z]{2}") String issuingCountry,
            @NotNull LocalDate documentExpiryDate
    ) {}

    public record Segment(
            @Schema(description = "Identificador de la tarifa base del vuelo", example = "42")
            @NotNull @Positive Long fareId,
            @Schema(description = "Identificador de la tarifa comercial", example = "2")
            @NotNull @Positive Long commercialFareId,
            @Schema(description = "Datos de todos los pasajeros de la reserva")
            @NotEmpty @Size(max = 8) List<@NotNull @Valid PassengerSelection> passengers
    ) {}

    public record PassengerSelection(
            @Schema(description = "Número del pasajero dentro de la reserva (1 a 8)")
            @NotNull @Min(1) @Max(8) Integer passengerNumber,
            @Schema(description = "Identificador físico del asiento; nulo para asignarlo durante el check-in", example = "231")
            @Positive Long seatId,
            @Schema(description = "Identificadores de los extras de equipaje; la mochila básica se añade automáticamente")
            @NotNull @Size(max = 10) List<@NotNull @Positive Long> baggageOptionIds
    ) {}
}

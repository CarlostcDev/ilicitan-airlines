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
        @Schema(accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9_-]{43}$") String checkoutToken,
        @NotBlank @Email @Size(max = 255) String contactEmail,
        @Pattern(regexp = "^\\+?[0-9 ()-]{7,30}$") String contactPhone,
        @NotNull @Min(1) @Max(8) Integer adultPassengers,
        @NotNull @Min(0) @Max(7) Integer minorPassengers,
        @NotEmpty @Size(max = 8) List<@NotNull @Valid Passenger> passengers,
        @NotEmpty @Size(max = 2) List<@NotNull @Valid Segment> segments
) {
    public record Passenger(
            @NotNull @Min(1) @Max(8) Integer passengerNumber,
            @NotBlank @Size(max = 50) String firstName,
            @NotBlank @Size(max = 100) String lastName,
            @NotNull @PastOrPresent LocalDate birthDate,
            @NotNull Gender gender,
            @NotBlank @Pattern(regexp = "[A-Z]{2}") String nationalityCountry,
            @NotNull DocumentType documentType,
            @Schema(accessMode = Schema.AccessMode.WRITE_ONLY)
            @NotBlank @Size(max = 50) String documentNumber,
            @NotBlank @Pattern(regexp = "[A-Z]{2}") String issuingCountry,
            @NotNull LocalDate documentExpiryDate
    ) {}

    public record Segment(
            @NotNull @Positive Long fareId,
            @NotEmpty @Size(max = 8) List<@NotNull @Valid PassengerSelection> passengers
    ) {}

    public record PassengerSelection(
            @NotNull @Min(1) @Max(8) Integer passengerNumber,
            @Positive Long flightSeatId,
            @NotNull @Size(max = 10) List<@NotNull @Positive Long> baggageOptionIds
    ) {}
}
package com.ilicitan_airlines.backend.reservation.validation;

import com.ilicitan_airlines.backend.flight.entity.Flight;
import com.ilicitan_airlines.backend.flight.entity.FlightFare;
import com.ilicitan_airlines.backend.flight.enums.FlightStatus;
import com.ilicitan_airlines.backend.flight.repository.FlightFareRepository;
import com.ilicitan_airlines.backend.flight.repository.FlightSeatRepository;
import com.ilicitan_airlines.backend.global.enums.DocumentType;
import com.ilicitan_airlines.backend.information.entity.BaggageOption;
import com.ilicitan_airlines.backend.location.enums.AirportStatus;
import com.ilicitan_airlines.backend.reservation.dto.user.request.CreateReservationRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class ReservationServiceValidator {
    private static final Set<String> COUNTRIES = Set.of(Locale.getISOCountries());

    private ReservationServiceValidator() {}

    public static void validateRequest(CreateReservationRequest request) {
        int totalPassengers = request.adultPassengers() + request.minorPassengers();

        if (totalPassengers < 1 || totalPassengers > 8 || request.passengers().size() != totalPassengers) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Número de pasajeros inválido");
        }

        Set<Integer> expectedPassengers = IntStream.rangeClosed(1, totalPassengers)
                .boxed()
                .collect(Collectors.toSet());

        Set<Integer> passengerNumbers = request.passengers().stream()
                .map(CreateReservationRequest.Passenger::passengerNumber)
                .collect(Collectors.toSet());

        if (!passengerNumbers.equals(expectedPassengers)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Numeración de pasajeros inválida");
        }

        Set<DocumentKey> documents = new HashSet<>();

        for (var passenger : request.passengers()) {
            if (!COUNTRIES.contains(passenger.nationalityCountry()) || !COUNTRIES.contains(passenger.issuingCountry())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Código de país inválido");
            }

            DocumentKey document = new DocumentKey(
                    passenger.issuingCountry(),
                    passenger.documentType(),
                    passenger.documentNumber().trim().toUpperCase(Locale.ROOT)
            );

            if (!documents.add(document)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Existen documentos de pasajeros duplicados");
            }
        }

        for (var segment : request.segments()) {
            Set<Integer> segmentPassengers = segment.passengers().stream()
                    .map(CreateReservationRequest.PassengerSelection::passengerNumber)
                    .collect(Collectors.toSet());

            if (segment.passengers().size() != totalPassengers || !segmentPassengers.equals(expectedPassengers)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Asignaciones de pasajeros inválidas");
            }

            Set<Long> selectedSeats = new HashSet<>();

            for (var passenger : segment.passengers()) {
                if (passenger.flightSeatId() != null && !selectedSeats.add(passenger.flightSeatId())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Existen asientos duplicados");
                }

                if (new HashSet<>(passenger.baggageOptionIds()).size() != passenger.baggageOptionIds().size()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Existen equipajes duplicados");
                }
            }
        }
    }

    public static void validateItinerary(CreateReservationRequest request, List<FlightFare> fares,
                                         LocalDateTime checkoutExpiresAtUtc) {
        FlightFare outboundFare = fares.getFirst();
        Flight outbound = outboundFare.getFlight();

        LocalDate travelStartDate = toLocalDate(outbound.getScheduledDepartureUtc(), outbound.getOrigin().getTimezone());
        LocalDate travelEndDate = travelStartDate;

        for (FlightFare fare : fares) {
            Flight flight = fare.getFlight();

            if (flight.getStatus() != FlightStatus.SCHEDULED && flight.getStatus() != FlightStatus.DELAYED) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El vuelo no está disponible");
            }

            if (flight.getOrigin().getStatus() != AirportStatus.ACTIVE || flight.getDestination().getStatus() != AirportStatus.ACTIVE) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Uno de los aeropuertos no está disponible");
            }

            if (!effectiveDeparture(flight).isAfter(checkoutExpiresAtUtc)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El plazo de reserva del vuelo ha finalizado");
            }

            if (!fare.getCabinClass().getId().equals(outboundFare.getCabinClass().getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Las clases de cabina no coinciden");
            }

            LocalDate departureDate = toLocalDate(flight.getScheduledDepartureUtc(), flight.getOrigin().getTimezone());
            LocalDate arrivalDate = toLocalDate(effectiveArrival(flight), flight.getDestination().getTimezone());

            if (departureDate.isAfter(travelEndDate)) travelEndDate = departureDate;
            if (arrivalDate.isAfter(travelEndDate)) travelEndDate = arrivalDate;
        }

        if (fares.size() == 2) {
            Flight inbound = fares.get(1).getFlight();

            if (!outbound.getOrigin().getId().equals(inbound.getDestination().getId())
                    || !outbound.getDestination().getId().equals(inbound.getOrigin().getId())
                    || !effectiveDeparture(inbound).isAfter(effectiveArrival(outbound))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Trayecto de vuelta inválido");
            }
        }

        for (var passenger : request.passengers()) {
            if (passenger.birthDate().isAfter(travelStartDate)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Fecha de nacimiento inválida");
            }

            int age = Period.between(passenger.birthDate(), travelStartDate).getYears();
            boolean adult = passenger.passengerNumber() <= request.adultPassengers();

            if (adult != (age >= 13)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La edad del pasajero no corresponde a su categoría");
            }

            if (passenger.documentExpiryDate().isBefore(travelEndDate)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El documento caduca antes de finalizar el viaje");
            }
        }
    }

    public static void validateAvailability(CreateReservationRequest.Segment segment, int totalPassengers,
                                            FlightFareRepository.FareAvailability availability,
                                            List<FlightSeatRepository.SeatMapRow> seatMap,
                                            List<BaggageOption> activeBaggages) {
        if (availability == null || availability.getAvailableSeats() < totalPassengers) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No hay suficientes plazas disponibles");
        }

        Map<Long, FlightSeatRepository.SeatMapRow> seats = seatMap.stream()
                .collect(Collectors.toMap(FlightSeatRepository.SeatMapRow::getId, seat -> seat));

        Set<Long> baggageIds = activeBaggages.stream()
                .map(BaggageOption::getId)
                .collect(Collectors.toSet());

        for (var passenger : segment.passengers()) {
            if (passenger.flightSeatId() != null) {
                var seat = seats.get(passenger.flightSeatId());

                if (seat == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El asiento no pertenece a la tarifa seleccionada");
                }

                if (seat.getAvailable() != 1) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "El asiento seleccionado ya no está disponible");
                }
            }

            if (!baggageIds.containsAll(passenger.baggageOptionIds())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El equipaje seleccionado ya no está disponible");
            }
        }
    }

    private static LocalDateTime effectiveDeparture(Flight flight) {
        return flight.getEstimatedDepartureUtc() != null
                ? flight.getEstimatedDepartureUtc() : flight.getScheduledDepartureUtc();
    }

    private static LocalDateTime effectiveArrival(Flight flight) {
        return flight.getEstimatedArrivalUtc() != null
                ? flight.getEstimatedArrivalUtc() : flight.getScheduledArrivalUtc();
    }

    private static LocalDate toLocalDate(LocalDateTime utc, String timezone) {
        return utc.atOffset(ZoneOffset.UTC).atZoneSameInstant(ZoneId.of(timezone)).toLocalDate();
    }

    private record DocumentKey(String issuingCountry, DocumentType documentType, String documentNumber) {}
}
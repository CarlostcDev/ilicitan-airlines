package com.ilicitan_airlines.backend.flight.service;

import com.ilicitan_airlines.backend.flight.dto.user.request.FlightSearchRequest;
import com.ilicitan_airlines.backend.flight.dto.user.response.FlightFareOptionResponse;
import com.ilicitan_airlines.backend.flight.dto.user.response.FlightOptionResponse;
import com.ilicitan_airlines.backend.flight.dto.user.response.FlightSearchResponse;
import com.ilicitan_airlines.backend.flight.entity.Flight;
import com.ilicitan_airlines.backend.flight.enums.FlightStatus;
import com.ilicitan_airlines.backend.flight.repository.FlightFareRepository;
import com.ilicitan_airlines.backend.flight.repository.FlightRepository;
import com.ilicitan_airlines.backend.flight.validation.FlightServiceValidator;
import com.ilicitan_airlines.backend.global.validation.ServiceValidator;
import com.ilicitan_airlines.backend.location.entity.Airport;
import com.ilicitan_airlines.backend.location.repository.AirportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FlightService {
    private final FlightRepository flightRepository;
    private final FlightFareRepository flightFareRepository;
    private final AirportRepository airportRepository;

    @Transactional(readOnly = true)
    public FlightSearchResponse searchFlights(FlightSearchRequest request) {
        ServiceValidator.validate(request);
        FlightServiceValidator.validateSearch(request);

        Airport origin = airportRepository.findByIataCode(request.originIata())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el aeropuerto de origen"));
        Airport destination = airportRepository.findByIataCode(request.destinationIata())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el aeropuerto de destino"));

        LocalDateTime nowUtc = LocalDateTime.now(ZoneOffset.UTC);

        List<FlightOptionResponse> outboundFlights = findFlights(origin, destination, request.departureDate(), request.passengers(), request.cabinClass(), nowUtc);
        List<FlightOptionResponse> returnFlights = request.returnDate() != null
                ? findFlights(destination, origin, request.returnDate(), request.passengers(), request.cabinClass(), nowUtc)
                : List.of();

        return new FlightSearchResponse(outboundFlights, returnFlights);
    }

    private List<FlightOptionResponse> findFlights(Airport origin, Airport destination, LocalDate date, Integer passengers, String cabinClass, LocalDateTime nowUtc) {
        ZoneId originZone = ZoneId.of(origin.getTimezone());

        LocalDateTime startUtc = date
                .atStartOfDay(originZone)
                .withZoneSameInstant(ZoneOffset.UTC)
                .toLocalDateTime();
        LocalDateTime endUtc = date
                .plusDays(1)
                .atStartOfDay(originZone)
                .withZoneSameInstant(ZoneOffset.UTC)
                .toLocalDateTime();

        List<Flight> flights = flightRepository.searchFlights(
                origin.getId(),
                destination.getId(),
                startUtc,
                endUtc,
                nowUtc,
                List.of(FlightStatus.SCHEDULED, FlightStatus.DELAYED)
        );

        if (flights.isEmpty()) return List.of();

        List<Long> flightIds = flights.stream().map(Flight::getId).toList();

        Map<Long, List<FlightFareRepository.FareAvailability>> faresByFlight = flightFareRepository.findAvailableFares(flightIds, cabinClass)
                .stream()
                .filter(fare -> fare.getAvailableSeats() >= passengers)
                .collect(Collectors.groupingBy(FlightFareRepository.FareAvailability::getFlightId));

        List<FlightOptionResponse> results = new ArrayList<>();

        for (Flight flight : flights) {
            List<FlightFareOptionResponse> fares = faresByFlight.getOrDefault(flight.getId(), List.of())
                    .stream()
                    .map(fare -> toFlightFareOptionResponse(fare, passengers))
                    .toList();

            if (!fares.isEmpty()) {
                results.add(toFlightOptionResponse(flight, fares));
            }
        }

        return results;
    }

    private FlightOptionResponse toFlightOptionResponse(Flight flight, List<FlightFareOptionResponse> fares) {
        String originTimezone = flight.getOrigin().getTimezone();
        String destinationTimezone = flight.getDestination().getTimezone();

        return new FlightOptionResponse(
                flight.getId(),
                flight.getFlightIata(),
                flight.getOrigin().getIataCode(),
                flight.getDestination().getIataCode(),
                toLocalTime(flight.getScheduledDepartureUtc(), originTimezone),
                toLocalTime(flight.getScheduledArrivalUtc(), destinationTimezone),
                toLocalTime(flight.getEstimatedDepartureUtc(), originTimezone),
                toLocalTime(flight.getEstimatedArrivalUtc(), destinationTimezone),
                Duration.between(flight.getScheduledDepartureUtc(), flight.getScheduledArrivalUtc()).toMinutes(),
                flight.getStatus(),
                fares
        );
    }

    private FlightFareOptionResponse toFlightFareOptionResponse(FlightFareRepository.FareAvailability fare, Integer passengers) {
        return new FlightFareOptionResponse(
                fare.getId(),
                fare.getFareCode(),
                fare.getCabinClassCode(),
                fare.getCabinClassName(),
                fare.getAvailableSeats(),
                fare.getBasePrice(),
                fare.getBasePrice().multiply(BigDecimal.valueOf(passengers)),
                fare.getCurrency(),
                fare.getBaggageAllowance(),
                fare.getRefundable() == 1,
                fare.getChangeable() == 1
        );
    }

    private LocalDateTime toLocalTime(LocalDateTime utc, String timezone) {
        if (utc == null) return null;
        return utc.atOffset(ZoneOffset.UTC)
                .atZoneSameInstant(ZoneId.of(timezone))
                .toLocalDateTime();
    }
}
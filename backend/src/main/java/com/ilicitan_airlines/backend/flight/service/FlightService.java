package com.ilicitan_airlines.backend.flight.service;

import com.ilicitan_airlines.backend.flight.dto.user.request.FlightSearchRequest;
import com.ilicitan_airlines.backend.flight.dto.user.request.FlightStatusRequest;
import com.ilicitan_airlines.backend.flight.dto.user.request.GlobalFlightSearchRequest;
import com.ilicitan_airlines.backend.flight.dto.user.response.*;
import com.ilicitan_airlines.backend.flight.entity.Flight;
import com.ilicitan_airlines.backend.flight.mapper.FlightFareMapper;
import com.ilicitan_airlines.backend.flight.enums.FlightStatus;
import com.ilicitan_airlines.backend.flight.repository.FlightFareRepository;
import com.ilicitan_airlines.backend.flight.repository.FlightRepository;
import com.ilicitan_airlines.backend.flight.validation.FlightServiceValidator;
import com.ilicitan_airlines.backend.global.validation.ServiceValidator;
import com.ilicitan_airlines.backend.location.dto.user.response.AirportUserResponse;
import com.ilicitan_airlines.backend.location.entity.Airport;
import com.ilicitan_airlines.backend.location.enums.AirportStatus;
import com.ilicitan_airlines.backend.location.repository.AirportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class FlightService {
    private static final ZoneOffset MAX_LOCAL_OFFSET = ZoneOffset.ofHours(14);
    private static final ZoneOffset MIN_LOCAL_OFFSET = ZoneOffset.ofHours(-12);
    private final FlightRepository flightRepository;
    private final FlightFareRepository flightFareRepository;
    private final AirportRepository airportRepository;
    private final CommercialFareService commercialFareService;

    @Transactional
    public void startBoarding(Long flightId) {
        Flight flight = flightRepository.findByIdForUpdate(flightId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vuelo no encontrado"));
        if (flight.getStatus() == FlightStatus.BOARDING) return;
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        LocalDateTime departure = flight.getEstimatedDepartureUtc() != null ? flight.getEstimatedDepartureUtc() : flight.getScheduledDepartureUtc();
        if ((flight.getStatus() != FlightStatus.SCHEDULED && flight.getStatus() != FlightStatus.DELAYED)
                || now.isBefore(flight.getScheduledDepartureUtc().minusHours(1)) || !now.isBefore(departure)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El embarque solo puede empezar tras el cierre del check-in y antes de la salida");
        }
        flight.startBoarding();
    }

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

        var commercialFares = commercialFareService.getAll();
        if (commercialFares.isEmpty()) return List.of();

        List<FlightOptionResponse> results = new ArrayList<>();

        for (Flight flight : flights) {
            List<FlightFareOptionResponse> fares = faresByFlight.getOrDefault(flight.getId(), List.of())
                    .stream()
                    .map(fare -> FlightFareMapper.toResponse(fare, passengers, commercialFares, flight.getAircraft().getStarlink()))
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
                flight.getAircraft().getAircraftModel().getManufacturer() + " " + flight.getAircraft().getAircraftModel().getModel(),
                fares
        );
    }

    private LocalDateTime toLocalTime(LocalDateTime utc, String timezone) {
        if (utc == null) return null;
        return utc.atOffset(ZoneOffset.UTC)
                .atZoneSameInstant(ZoneId.of(timezone))
                .toLocalDateTime();
    }

    @Transactional(readOnly = true)
    public List<GlobalFlightDestinationResponse> searchGlobalFlights(GlobalFlightSearchRequest request) {
        ServiceValidator.validate(request);

        if (request.returnDate() != null && request.returnDate().isBefore(request.departureDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha de vuelta no puede ser anterior a la fecha de ida");
        }

        Airport origin = airportRepository.findByIataCode(request.originIata())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el aeropuerto de origen"));

        if (origin.getStatus() != AirportStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El aeropuerto de origen no está activo");
        }

        LocalDateTime nowUtc = LocalDateTime.now(ZoneOffset.UTC);
        List<FlightStatus> statuses = List.of(FlightStatus.SCHEDULED, FlightStatus.DELAYED);

        List<Flight> outboundFlights = flightRepository.searchGlobalOutboundFlights(
                origin.getId(),
                AirportStatus.ACTIVE,
                startOfDayUtc(request.departureDate(), origin),
                startOfDayUtc(request.departureDate().plusDays(1), origin),
                nowUtc,
                statuses
        );

        if (outboundFlights.isEmpty()) return List.of();

        Map<Long, List<Flight>> outboundByDestination = outboundFlights.stream()
                .collect(Collectors.groupingBy(flight -> flight.getDestination().getId()));

        List<Flight> returnFlights = request.returnDate() != null
                ? findGlobalReturnFlights(origin, outboundFlights, request.returnDate(), nowUtc, statuses)
                : List.of();

        Map<Long, List<Flight>> returnsByOrigin = returnFlights.stream()
                .collect(Collectors.groupingBy(flight -> flight.getOrigin().getId()));

        List<Long> flightIds = Stream.concat(outboundFlights.stream(), returnFlights.stream())
                .map(Flight::getId)
                .distinct()
                .toList();

        var commercialFares = commercialFareService.getAll();
        if (commercialFares.isEmpty()) return List.of();
        var minSurcharge = commercialFares.getFirst().getSurcharge();

        Map<Long, BigDecimal> prices = flightFareRepository.findAvailableFares(flightIds, request.cabinClass())
                .stream()
                .filter(fare -> fare.getAvailableSeats() >= request.passengers())
                .collect(Collectors.toMap(
                        FlightFareRepository.FareAvailability::getFlightId,
                        fare -> fare.getBasePrice().add(minSurcharge).multiply(BigDecimal.valueOf(request.passengers())),
                        BigDecimal::min
                ));

        List<GlobalFlightDestinationResponse> results = new ArrayList<>();

        outboundByDestination.forEach((destinationId, flights) -> {
            BigDecimal cheapestPrice = findCheapestGlobalPrice(
                    flights,
                    returnsByOrigin.getOrDefault(destinationId, List.of()),
                    prices,
                    request.returnDate() != null
            );

            if (cheapestPrice != null) {
                Airport destination = flights.getFirst().getDestination();

                results.add(new GlobalFlightDestinationResponse(
                        toAirportUserResponse(destination),
                        cheapestPrice
                ));
            }
        });

        return results.stream().sorted(Comparator.comparing(GlobalFlightDestinationResponse::cheapestPrice)).toList();
    }

    private List<Flight> findGlobalReturnFlights(Airport origin, List<Flight> outboundFlights, LocalDate returnDate,
                                                 LocalDateTime nowUtc, List<FlightStatus> statuses) {
        List<Airport> destinations = outboundFlights.stream()
                .map(Flight::getDestination)
                .distinct()
                .toList();

        List<Long> destinationIds = destinations.stream()
                .map(Airport::getId)
                .toList();

        LocalDateTime startUtc = destinations.stream()
                .map(airport -> startOfDayUtc(returnDate, airport))
                .min(LocalDateTime::compareTo)
                .orElseThrow();

        LocalDateTime endUtc = destinations.stream()
                .map(airport -> startOfDayUtc(returnDate.plusDays(1), airport))
                .max(LocalDateTime::compareTo)
                .orElseThrow();

        return flightRepository.searchGlobalReturnFlights(
                        origin.getId(),
                        destinationIds,
                        startUtc,
                        endUtc,
                        nowUtc,
                        statuses
                )
                .stream()
                .filter(flight -> toLocalTime(
                        flight.getScheduledDepartureUtc(),
                        flight.getOrigin().getTimezone()
                ).toLocalDate().equals(returnDate))
                .toList();
    }

    private BigDecimal findCheapestGlobalPrice(List<Flight> outboundFlights, List<Flight> returnFlights,
                                               Map<Long, BigDecimal> prices, boolean isRoundTrip) {
        BigDecimal cheapestPrice = null;

        for (Flight outbound : outboundFlights) {
            BigDecimal outboundPrice = prices.get(outbound.getId());

            if (outboundPrice == null) continue;

            if (!isRoundTrip) {
                cheapestPrice = cheapestPrice == null ? outboundPrice : cheapestPrice.min(outboundPrice);
                continue;
            }

            LocalDateTime outboundArrival = outbound.getEstimatedArrivalUtc() != null
                    ? outbound.getEstimatedArrivalUtc()
                    : outbound.getScheduledArrivalUtc();

            for (Flight inbound : returnFlights) {
                BigDecimal returnPrice = prices.get(inbound.getId());

                if (returnPrice == null) continue;

                LocalDateTime returnDeparture = inbound.getEstimatedDepartureUtc() != null
                        ? inbound.getEstimatedDepartureUtc()
                        : inbound.getScheduledDepartureUtc();

                if (!returnDeparture.isAfter(outboundArrival)) continue;

                BigDecimal totalPrice = outboundPrice.add(returnPrice);
                cheapestPrice = cheapestPrice == null ? totalPrice : cheapestPrice.min(totalPrice);
            }
        }

        return cheapestPrice;
    }

    @Transactional(readOnly = true)
    public FlightStatusResponse getFlightStatus(FlightStatusRequest request) {
        ServiceValidator.validate(request);
        String flightIata = request.flightIata().toUpperCase(Locale.ROOT);
        LocalDate departureDate = request.departureDate();
        LocalDateTime startUtc = departureDate.atStartOfDay(MAX_LOCAL_OFFSET).withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();
        LocalDateTime endUtc = departureDate.plusDays(1).atStartOfDay(MIN_LOCAL_OFFSET).withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();
        List<Flight> flights = flightRepository.findFlightStatusCandidates(flightIata, startUtc, endUtc)
                .stream()
                .filter(flight -> flight.getScheduledDepartureUtc()
                        .atOffset(ZoneOffset.UTC)
                        .atZoneSameInstant(ZoneId.of(flight.getOrigin().getTimezone()))
                        .toLocalDate()
                        .equals(departureDate))
                .toList();

        if (flights.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el vuelo indicado para esa fecha");
        }

        if (flights.size() > 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Se encontraron varios vuelos con ese código y fecha");
        }

        return toFlightStatusResponse(flights.getFirst(), LocalDateTime.now(ZoneOffset.UTC));
    }

    private FlightStatusResponse toFlightStatusResponse(Flight flight, LocalDateTime nowUtc) {
        LocalDateTime departureUtc;
        LocalDateTime arrivalUtc;
        long durationMinutes;

        switch (flight.getStatus()) {
            case SCHEDULED, BOARDING, DELAYED -> {
                departureUtc = flight.getScheduledDepartureUtc();
                arrivalUtc = flight.getScheduledArrivalUtc();
                durationMinutes = calculateDurationMinutes(departureUtc, arrivalUtc);
            }
            case DEPARTED -> {
                departureUtc = flight.getEstimatedDepartureUtc() != null
                        ? flight.getEstimatedDepartureUtc()
                        : flight.getScheduledDepartureUtc();

                arrivalUtc = flight.getScheduledArrivalUtc();

                long remainingSeconds = Duration.between(nowUtc, arrivalUtc).getSeconds();
                durationMinutes = remainingSeconds <= 0 ? 0 : (remainingSeconds + 59) / 60;
            }
            case ARRIVED -> {
                departureUtc = flight.getEstimatedDepartureUtc() != null
                        ? flight.getEstimatedDepartureUtc()
                        : flight.getScheduledDepartureUtc();

                arrivalUtc = flight.getEstimatedArrivalUtc() != null
                        ? flight.getEstimatedArrivalUtc()
                        : flight.getScheduledArrivalUtc();

                durationMinutes = calculateDurationMinutes(departureUtc, arrivalUtc);
            }
            case CANCELLED -> {
                departureUtc = null;
                arrivalUtc = null;
                durationMinutes = calculateDurationMinutes(
                        flight.getScheduledDepartureUtc(),
                        flight.getScheduledArrivalUtc()
                );
            }
            default -> throw new IllegalStateException("Estado de vuelo no soportado");
        }

        String aircraftModel = flight.getAircraft().getAircraftModel().getManufacturer()
                + " " + flight.getAircraft().getAircraftModel().getModel();

        return new FlightStatusResponse(
                flight.getFlightIata(),
                aircraftModel,
                toUtcOffset(departureUtc),
                toUtcOffset(arrivalUtc),
                flight.getOrigin().getTimezone(),
                flight.getDestination().getTimezone(),
                toAirportUserResponse(flight.getOrigin()),
                toAirportUserResponse(flight.getDestination()),
                durationMinutes,
                flight.getStatus()
        );
    }

    private long calculateDurationMinutes(LocalDateTime departureUtc, LocalDateTime arrivalUtc) {
        return Math.max(0, Duration.between(departureUtc, arrivalUtc).toMinutes());
    }

    private OffsetDateTime toUtcOffset(LocalDateTime utc) {
        return utc != null ? utc.atOffset(ZoneOffset.UTC) : null;
    }

    private LocalDateTime startOfDayUtc(LocalDate date, Airport airport) {
        return date.atStartOfDay(ZoneId.of(airport.getTimezone()))
                .withZoneSameInstant(ZoneOffset.UTC)
                .toLocalDateTime();
    }

    private AirportUserResponse toAirportUserResponse(Airport airport) {
        return new AirportUserResponse(
                airport.getId(),
                airport.getIataCode(),
                airport.getCity().getName(),
                airport.getName(),
                airport.getCity().getCountry().getName(),
                airport.getCity().getBannerCityUrl(),
                airport.getLatitude(),
                airport.getLongitude()
        );
    }
}
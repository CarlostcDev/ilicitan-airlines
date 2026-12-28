package com.ilicitan_airlines.backend.reservation.service;

import com.ilicitan_airlines.backend.flight.entity.CommercialFare;
import com.ilicitan_airlines.backend.flight.entity.FlightFare;
import com.ilicitan_airlines.backend.flight.repository.FlightFareRepository;
import com.ilicitan_airlines.backend.flight.repository.FlightRepository;
import com.ilicitan_airlines.backend.flight.repository.FlightSeatRepository;
import com.ilicitan_airlines.backend.flight.service.CommercialFareService;
import com.ilicitan_airlines.backend.flight.service.FlightSeatService;
import com.ilicitan_airlines.backend.identify.entity.UserAccount;
import com.ilicitan_airlines.backend.identify.enums.UserAccountStatus;
import com.ilicitan_airlines.backend.identify.repository.UserAccountRepository;
import com.ilicitan_airlines.backend.identify.service.PassengerDocumentCryptoService;
import com.ilicitan_airlines.backend.identify.service.TokenService;
import com.ilicitan_airlines.backend.information.entity.Baggage;
import com.ilicitan_airlines.backend.information.entity.BaggageOption;
import com.ilicitan_airlines.backend.information.entity.Ticket;
import com.ilicitan_airlines.backend.information.enums.BaggageStatus;
import com.ilicitan_airlines.backend.information.enums.BaggageType;
import com.ilicitan_airlines.backend.information.enums.TicketStatus;
import com.ilicitan_airlines.backend.information.repository.BaggageOptionRepository;
import com.ilicitan_airlines.backend.information.repository.BaggageRepository;
import com.ilicitan_airlines.backend.information.repository.TicketRepository;
import com.ilicitan_airlines.backend.payment.entity.Payment;
import com.ilicitan_airlines.backend.payment.enums.PaymentStatus;
import com.ilicitan_airlines.backend.payment.repository.PaymentRepository;
import com.ilicitan_airlines.backend.reservation.dto.user.request.CreateReservationRequest;
import com.ilicitan_airlines.backend.reservation.dto.user.response.ReservationCheckoutResponse;
import com.ilicitan_airlines.backend.reservation.entity.Reservation;
import com.ilicitan_airlines.backend.reservation.entity.ReservationFlight;
import com.ilicitan_airlines.backend.reservation.entity.ReservationPassenger;
import com.ilicitan_airlines.backend.reservation.enums.ReservationFlightStatus;
import com.ilicitan_airlines.backend.reservation.enums.ReservationStatus;
import com.ilicitan_airlines.backend.reservation.repository.ReservationFlightRepository;
import com.ilicitan_airlines.backend.reservation.repository.ReservationPassengerRepository;
import com.ilicitan_airlines.backend.reservation.repository.ReservationRepository;
import com.ilicitan_airlines.backend.reservation.validation.ReservationServiceValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationService {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final String BOOKING_REFERENCE_CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("99999999.99");

    private final ReservationRepository reservationRepository;
    private final ReservationPassengerRepository reservationPassengerRepository;
    private final ReservationFlightRepository reservationFlightRepository;
    private final FlightRepository flightRepository;
    private final FlightFareRepository flightFareRepository;
    private final FlightSeatRepository flightSeatRepository;
    private final FlightSeatService flightSeatService;
    private final CommercialFareService commercialFareService;
    private final BaggageOptionRepository baggageOptionRepository;
    private final BaggageRepository baggageRepository;
    private final TicketRepository ticketRepository;
    private final PaymentRepository paymentRepository;
    private final UserAccountRepository userAccountRepository;
    private final PassengerDocumentCryptoService passengerDocumentCryptoService;
    private final TokenService tokenService;

    @Value("${reservation.checkout-expiration-minutes}")
    private long checkoutExpirationMinutes;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ReservationCheckoutResponse createReservation(Long userId, CreateReservationRequest request) {
        ReservationServiceValidator.validateRequest(request);

        UserAccount user = resolveUser(userId);
        if (user == null && (request.contactEmail() == null || request.contactEmail().isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo de contacto es obligatorio para invitados");
        }
        byte[] checkoutTokenHash = tokenService.hashOpaqueToken(request.checkoutToken());

        var existing = findExistingCheckout(checkoutTokenHash, userId);
        if (existing.isPresent()) return existing.get();

        List<FlightFare> fares = lockFares(request);

        existing = findExistingCheckout(checkoutTokenHash, userId);
        if (existing.isPresent()) return existing.get();

        LocalDateTime checkoutExpiresAt = LocalDateTime.now(ZoneOffset.UTC).plusMinutes(checkoutExpirationMinutes);

        ReservationServiceValidator.validateItinerary(request, fares, checkoutExpiresAt);

        List<BaggageOption> activeBaggages = baggageOptionRepository.findAllByStatusOrderByIdAsc(BaggageStatus.ACTIVE);
        if (activeBaggages.stream().noneMatch(baggage -> baggage.getType() == BaggageType.PERSONAL_ITEM
                && baggage.getPrice().signum() == 0 && baggage.getWeight().compareTo(BigDecimal.valueOf(7)) == 0)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No está configurada la mochila básica gratuita de 7 kg");
        }
        List<PricedSegment> pricedSegments = new ArrayList<>();
        int totalPassengers = request.passengers().size();

        for (int i = 0; i < fares.size(); i++) {
            pricedSegments.add(priceSegment(request.segments().get(i), fares.get(i), totalPassengers, activeBaggages));
        }

        BigDecimal totalAmount = pricedSegments.stream()
                .map(PricedSegment::totalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalAmount.signum() <= 0 || totalAmount.compareTo(MAX_AMOUNT) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Importe de la reserva inválido");
        }

        try {
            Reservation reservation = reservationRepository.save(
                    Reservation.builder()
                            .userAccount(user)
                            .bookingReference(generateBookingReference())
                            .status(ReservationStatus.PENDING)
                            .contactEmail(user == null ? request.contactEmail().trim() : user.getEmail())
                            .contactPhone(request.contactPhone())
                            .totalAmount(totalAmount)
                            .checkoutTokenHash(checkoutTokenHash)
                            .checkoutExpiresAt(checkoutExpiresAt)
                            .build()
            );

            Map<Integer, ReservationPassenger> passengers = savePassengers(reservation, request.passengers());

            for (int i = 0; i < pricedSegments.size(); i++) {
                saveSegment(reservation, pricedSegments.get(i), (byte) (i + 1), passengers);
            }

            paymentRepository.saveAndFlush(
                    Payment.builder()
                            .reservation(reservation)
                            .provider("STRIPE")
                            .amount(totalAmount)
                            .status(PaymentStatus.PENDING)
                            .build()
            );

            return toResponse(reservation);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se pudo completar la reserva. Inténtalo de nuevo", e);
        }
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void expireCheckout(Long reservationId) {
        Reservation reservation = reservationRepository.findByIdForUpdate(reservationId)
                .orElse(null);

        if (reservation == null || !reservation.isCheckoutExpired(LocalDateTime.now(ZoneOffset.UTC))) return;

        Payment payment = paymentRepository.findByReservationIdForUpdate(reservationId)
                .orElseThrow(() -> new IllegalStateException("La reserva no dispone de un pago asociado"));

        if (!payment.canExpireLocally()) return;

        reservationFlightRepository.findAllByReservation_Id(reservationId)
                .forEach(ReservationFlight::cancelPending);

        ticketRepository.findAllByReservationFlight_Reservation_Id(reservationId)
                .forEach(Ticket::cancelPending);

        payment.cancelPending();
        reservation.cancelPending();
    }

    private UserAccount resolveUser(Long userId) {
        if (userId == null) return null;

        return userAccountRepository.findByIdForUpdate(userId)
                .filter(user -> user.getStatus() == UserAccountStatus.ACTIVE && user.getEmailVerifiedAt() != null)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no disponible"));
    }

    private Optional<ReservationCheckoutResponse> findExistingCheckout(byte[] checkoutTokenHash, Long userId) {
        return reservationRepository.findByCheckoutTokenHash(checkoutTokenHash)
                .map(reservation -> {
                    Long ownerId = reservation.getUserAccount() != null ? reservation.getUserAccount().getId() : null;

                    if (!Objects.equals(ownerId, userId)) {
                        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada");
                    }

                    if (!reservation.isCheckoutActive(LocalDateTime.now(ZoneOffset.UTC))) {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "El proceso de reserva ya no está disponible");
                    }

                    return toResponse(reservation);
                });
    }

    private List<FlightFare> lockFares(CreateReservationRequest request) {
        List<Long> fareIds = request.segments().stream()
                .map(CreateReservationRequest.Segment::fareId)
                .distinct()
                .sorted()
                .toList();

        Map<Long, Long> flightIdsByFareId = new HashMap<>();

        for (Long fareId : fareIds) {
            Long flightId = flightFareRepository.findFlightIdById(fareId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarifa no encontrada"));

            flightIdsByFareId.put(fareId, flightId);
        }

        for (Long flightId : flightIdsByFareId.values().stream().distinct().sorted().toList()) {
            flightRepository.findByIdForUpdate(flightId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vuelo no encontrado"));
        }

        Map<Long, FlightFare> lockedFares = new HashMap<>();

        for (Long fareId : fareIds) {
            FlightFare fare = flightFareRepository.findByIdForUpdate(fareId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarifa no encontrada"));

            if (!Objects.equals(flightIdsByFareId.get(fareId), fare.getFlight().getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "La tarifa ha cambiado");
            }

            lockedFares.put(fareId, fare);
        }

        return request.segments().stream()
                .map(segment -> lockedFares.get(segment.fareId()))
                .toList();
    }

    private PricedSegment priceSegment(CreateReservationRequest.Segment segment, FlightFare fare,
                                       int totalPassengers, List<BaggageOption> activeBaggages) {
        Long flightId = fare.getFlight().getId();
        String cabinClass = fare.getCabinClass().getCode();

        var availability = flightFareRepository.findAvailableFares(List.of(flightId), cabinClass)
                .stream()
                .filter(option -> option.getId().equals(fare.getId()))
                .findFirst()
                .orElse(null);

        CommercialFare commercialFare = commercialFareService.getById(segment.commercialFareId());
        var seatMap = flightSeatRepository.findSeatMap(flightId, cabinClass);

        ReservationServiceValidator.validateAvailability(segment, totalPassengers, availability, seatMap, activeBaggages);

        Map<Long, FlightSeatRepository.SeatMapRow> seats = seatMap.stream()
                .collect(Collectors.toMap(FlightSeatRepository.SeatMapRow::getSeatId, seat -> seat));

        List<PricedPassengerSelection> selections = new ArrayList<>();

        for (var passenger : segment.passengers()) {
            Long seatId = passenger.seatId();

            BigDecimal seatPrice = seatId != null ? commercialFare.seatPrice(seats.get(seatId).getPrice()) : BigDecimal.ZERO;
            BigDecimal baseFare = commercialFare.priceFor(fare.getBasePrice());

            List<BaggageOption> baggages = activeBaggages.stream()
                    .filter(baggage -> baggage.getType() == BaggageType.PERSONAL_ITEM || passenger.baggageOptionIds().contains(baggage.getId()))
                    .toList();

            BigDecimal baggagePrice = baggages.stream()
                    .map(BaggageOption::getPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal totalAmount = baseFare.add(seatPrice).add(baggagePrice);

            selections.add(new PricedPassengerSelection(passenger.passengerNumber(), seatId, baggages, baseFare, seatPrice, totalAmount));
        }

        BigDecimal totalAmount = selections.stream()
                .map(PricedPassengerSelection::totalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new PricedSegment(fare, commercialFare, selections, totalAmount);
    }

    private Map<Integer, ReservationPassenger> savePassengers(Reservation reservation,
                                                              List<CreateReservationRequest.Passenger> passengers) {
        Map<Integer, ReservationPassenger> savedPassengers = new HashMap<>();

        for (var passenger : passengers) {
            byte passengerNumber = passenger.passengerNumber().byteValue();

            ReservationPassenger savedPassenger = reservationPassengerRepository.save(
                    ReservationPassenger.builder()
                            .reservation(reservation)
                            .passengerNumber(passengerNumber)
                            .firstName(passenger.firstName().trim())
                            .lastName(passenger.lastName().trim())
                            .birthDate(passenger.birthDate())
                            .gender(passenger.gender())
                            .nationalityCountry(passenger.nationalityCountry())
                            .documentType(passenger.documentType())
                            .documentNumberEncrypted(passengerDocumentCryptoService.encryptReservationDocument(
                                    passenger.documentNumber().trim(),
                                    reservation.getId(),
                                    passengerNumber
                            ))
                            .issuingCountry(passenger.issuingCountry())
                            .documentExpiryDate(passenger.documentExpiryDate())
                            .build()
            );

            savedPassengers.put(passenger.passengerNumber(), savedPassenger);
        }

        return savedPassengers;
    }

    private void saveSegment(Reservation reservation, PricedSegment segment, byte segmentNumber,
                             Map<Integer, ReservationPassenger> passengers) {
        FlightFare fare = segment.fare();

        ReservationFlight reservationFlight = reservationFlightRepository.save(
                ReservationFlight.builder()
                        .reservation(reservation)
                        .flight(fare.getFlight())
                        .flightFare(fare)
                        .commercialFare(segment.commercialFare())
                        .segmentNumber(segmentNumber)
                        .status(ReservationFlightStatus.PENDING)
                        .priceAmount(segment.totalAmount())
                        .build()
        );

        for (PricedPassengerSelection selection : segment.passengers()) {
            Ticket ticket = ticketRepository.save(
                    Ticket.builder()
                            .reservationFlight(reservationFlight)
                            .reservationPassenger(passengers.get(selection.passengerNumber()))
                            .flightSeat(selection.seatId() != null
                                    ? flightSeatService.materializeSeat(fare.getFlight().getId(), selection.seatId())
                                    : null)
                            .ticketNumber(generateTicketNumber())
                            .status(TicketStatus.PENDING)
                            .baseFare(selection.baseFare())
                            .seatSelectionPrice(selection.seatPrice())
                            .taxes(BigDecimal.ZERO)
                            .build()
            );

            for (BaggageOption baggage : selection.baggages()) {
                baggageRepository.save(
                        Baggage.builder()
                                .ticket(ticket)
                                .baggageOption(baggage)
                                .quantity((byte) 1)
                                .weight(baggage.getWeight())
                                .unitPrice(baggage.getPrice())
                                .build()
                );
            }
        }
    }

    private String generateBookingReference() {
        for (int attempt = 0; attempt < 10; attempt++) {
            StringBuilder reference = new StringBuilder(6);

            for (int i = 0; i < 6; i++) {
                reference.append(BOOKING_REFERENCE_CHARACTERS.charAt(
                        SECURE_RANDOM.nextInt(BOOKING_REFERENCE_CHARACTERS.length())
                ));
            }

            String value = reference.toString();
            if (!reservationRepository.existsByBookingReference(value)) return value;
        }

        throw new IllegalStateException("No se pudo generar una referencia de reserva");
    }

    private String generateTicketNumber() {
        for (int attempt = 0; attempt < 10; attempt++) {
            String number = Long.toString(SECURE_RANDOM.nextLong(1_000_000_000_000L, 10_000_000_000_000L));

            if (!ticketRepository.existsByTicketNumber(number)) return number;
        }

        throw new IllegalStateException("No se pudo generar un número de billete");
    }

    private ReservationCheckoutResponse toResponse(Reservation reservation) {
        return new ReservationCheckoutResponse(
                reservation.getId(),
                reservation.getBookingReference(),
                reservation.getStatus(),
                reservation.getTotalAmount(),
                reservation.getCheckoutExpiresAt()
        );
    }

    private record PricedPassengerSelection(
            Integer passengerNumber,
            Long seatId,
            List<BaggageOption> baggages,
            BigDecimal baseFare,
            BigDecimal seatPrice,
            BigDecimal totalAmount
    ) {}

    private record PricedSegment(
            FlightFare fare,
            CommercialFare commercialFare,
            List<PricedPassengerSelection> passengers,
            BigDecimal totalAmount
    ) {}
}
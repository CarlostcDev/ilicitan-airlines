package com.ilicitan_airlines.backend.information.service;

import com.ilicitan_airlines.backend.flight.repository.FlightRepository;
import com.ilicitan_airlines.backend.flight.repository.FlightSeatRepository;
import com.ilicitan_airlines.backend.flight.service.FlightSeatService;
import com.ilicitan_airlines.backend.information.dto.user.response.CheckinResponse;
import com.ilicitan_airlines.backend.information.entity.*;
import com.ilicitan_airlines.backend.information.enums.CheckinStatus;
import com.ilicitan_airlines.backend.information.enums.TicketStatus;
import com.ilicitan_airlines.backend.information.mapper.BcbpEncoder;
import com.ilicitan_airlines.backend.information.mapper.BoardingPassMapper;
import com.ilicitan_airlines.backend.information.repository.*;
import com.ilicitan_airlines.backend.information.validation.CheckinServiceValidator;
import com.ilicitan_airlines.backend.reservation.entity.ReservationFlight;
import com.ilicitan_airlines.backend.reservation.mapper.ReservationMapper;
import com.ilicitan_airlines.backend.reservation.repository.ReservationFlightRepository;
import com.ilicitan_airlines.backend.reservation.service.ReservationAccessService;
import lombok.RequiredArgsConstructor;
import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CheckinService {
    private final CheckinRepository checkinRepository;
    private final BoardingPassRepository boardingPassRepository;
    private final TicketRepository ticketRepository;
    private final FlightRepository flightRepository;
    private final ReservationFlightRepository reservationFlightRepository;
    private final FlightSeatRepository flightSeatRepository;
    private final FlightSeatService flightSeatService;
    private final ApiDataService apiDataService;
    private final ReservationAccessService accessService;
    private final EntityManager entityManager;

    @Transactional(readOnly = true)
    public CheckinResponse get(Long reservationId, Long segmentId, Jwt jwt, String token) {
        accessService.requireAccess(reservationId, jwt, token);
        ReservationFlight segment = requireSegment(reservationId, segmentId);
        var tickets = ticketRepository.findAllByReservationFlight_IdOrderByReservationPassenger_PassengerNumber(segmentId);
        return response(segment, tickets, LocalDateTime.now(ZoneOffset.UTC));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public CheckinResponse complete(Long reservationId, Long segmentId, Jwt jwt, String token) {
        accessService.lockAccess(reservationId, jwt, token);
        ReservationFlight segment = requireSegment(reservationId, segmentId);
        var flight = flightRepository.findByIdForUpdate(segment.getFlight().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vuelo no encontrado"));
        entityManager.refresh(flight);
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        var tickets = ticketRepository.findAllByReservationFlight_IdOrderByReservationPassenger_PassengerNumber(segmentId);
        if (isComplete(tickets)) return response(segment, tickets, now);
        CheckinServiceValidator.requireWindow(segment, now);
        if (tickets.isEmpty() || tickets.stream().anyMatch(ticket -> ticket.getStatus() != TicketStatus.CONFIRMED)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No todos los pasajeros pueden realizar el check-in");
        }
        Set<String> documents = new HashSet<>();
        for (Ticket ticket : tickets) {
            var data = apiDataService.ensureForCheckin(ticket);
            String key = data.issuingCountry() + ":" + data.documentType() + ":" + data.documentNumber().trim().toUpperCase(Locale.ROOT);
            if (!documents.add(key)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hay documentos de viaje duplicados en el vuelo");
        }
        var unassigned = tickets.stream().filter(ticket -> ticket.getFlightSeat() == null).toList();
        if (!unassigned.isEmpty()) assignSeats(segment, unassigned);
        long sequence = boardingPassRepository.findMaxSequence(segment.getFlight().getId());
        var checkins = checkinRepository.findAllByTicket_IdIn(tickets.stream().map(Ticket::getId).toList()).stream()
                .collect(Collectors.toMap(item -> item.getTicket().getId(), item -> item));
        for (Ticket ticket : tickets) {
            ticket.checkIn();
            Checkin checkin = checkins.get(ticket.getId());
            if (checkin == null) checkin = Checkin.builder().ticket(ticket).status(CheckinStatus.INACTIVE).build();
            checkin.complete(now);
            checkin = checkinRepository.save(checkin);
            boardingPassRepository.save(BoardingPass.builder().checkin(checkin).qrToken(BcbpEncoder.encode(ticket, ++sequence)).build());
        }
        boardingPassRepository.flush();
        return response(segment, tickets, now);
    }

    private void assignSeats(ReservationFlight segment, List<Ticket> unassigned) {
        var seats = new ArrayList<>(flightSeatRepository.findSeatMap(segment.getFlight().getId(), segment.getFlightFare().getCabinClass().getCode())
                .stream().filter(row -> row.getAvailable() == 1).map(FlightSeatRepository.SeatMapRow::getSeatId).toList());
        if (seats.size() < unassigned.size()) throw new ResponseStatusException(HttpStatus.CONFLICT, "No hay asientos suficientes para completar el check-in");
        Collections.shuffle(seats);
        for (int i = 0; i < unassigned.size(); i++) {
            unassigned.get(i).assignSeat(flightSeatService.materializeSeat(segment.getFlight().getId(), seats.get(i)));
        }
    }

    private ReservationFlight requireSegment(Long reservationId, Long segmentId) {
        return reservationFlightRepository.findByIdAndReservation_Id(segmentId, reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trayecto no encontrado"));
    }

    private CheckinResponse response(ReservationFlight segment, List<Ticket> tickets, LocalDateTime now) {
        boolean completed = isComplete(tickets);
        var departure = segment.getFlight().getScheduledDepartureUtc();
        var passes = boardingPassRepository.findAllByCheckin_Ticket_ReservationFlight_Id(segment.getId()).stream()
                .filter(pass -> CheckinServiceValidator.checkedIn(pass.getCheckin().getTicket().getStatus()))
                .sorted(Comparator.comparing(pass -> pass.getCheckin().getTicket().getReservationPassenger().getPassengerNumber()))
                .map(BoardingPassMapper::toResponse).toList();
        return new CheckinResponse(segment.getId(), ReservationMapper.utc(departure.minusHours(48)), ReservationMapper.utc(departure.minusHours(1)),
                !completed && !tickets.isEmpty() && tickets.stream().allMatch(ticket -> ticket.getStatus() == TicketStatus.CONFIRMED)
                        && CheckinServiceValidator.canCheckIn(segment, now), completed, passes);
    }

    private static boolean isComplete(List<Ticket> tickets) {
        return !tickets.isEmpty() && tickets.stream().allMatch(ticket -> CheckinServiceValidator.checkedIn(ticket.getStatus()));
    }
}

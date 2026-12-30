package com.ilicitan_airlines.backend.information.service;

import com.ilicitan_airlines.backend.flight.enums.FlightStatus;
import com.ilicitan_airlines.backend.flight.repository.FlightRepository;
import com.ilicitan_airlines.backend.information.dto.admin.request.BoardingPassScanAdminRequest;
import com.ilicitan_airlines.backend.information.dto.admin.response.BoardingPassScanAdminResponse;
import com.ilicitan_airlines.backend.information.enums.CheckinStatus;
import com.ilicitan_airlines.backend.information.enums.TicketStatus;
import com.ilicitan_airlines.backend.information.repository.BoardingPassRepository;
import com.ilicitan_airlines.backend.information.repository.TicketRepository;
import com.ilicitan_airlines.backend.reservation.enums.ReservationStatus;
import com.ilicitan_airlines.backend.reservation.repository.ReservationRepository;
import com.ilicitan_airlines.backend.reservation.repository.ReservationFlightRepository;
import com.ilicitan_airlines.backend.reservation.enums.ReservationFlightStatus;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class BoardingPassService {
    private final BoardingPassRepository boardingPassRepository;
    private final ReservationRepository reservationRepository;
    private final FlightRepository flightRepository;
    private final TicketRepository ticketRepository;
    private final ReservationFlightRepository reservationFlightRepository;
    private final EntityManager entityManager;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BoardingPassScanAdminResponse scan(BoardingPassScanAdminRequest request) {
        var pass = boardingPassRepository.findByQrToken(request.qrPayload())
                .filter(found -> found.getQrToken().equals(request.qrPayload()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarjeta de embarque no válida"));
        var ticket = pass.getCheckin().getTicket();
        var segment = ticket.getReservationFlight();
        if (!Objects.equals(segment.getFlight().getId(), request.flightId())) throw new ResponseStatusException(HttpStatus.CONFLICT, "La tarjeta corresponde a otro vuelo");
        var reservation = reservationRepository.findByIdForUpdate(segment.getReservation().getId()).orElseThrow();
        var flight = flightRepository.findByIdForUpdate(request.flightId()).orElseThrow();
        entityManager.refresh(flight);
        entityManager.refresh(reservation);
        entityManager.refresh(ticket);
        if (ticket.getStatus() == TicketStatus.BOARDED) throw new ResponseStatusException(HttpStatus.CONFLICT, "La tarjeta ya se ha utilizado");
        if (flight.getStatus() != FlightStatus.BOARDING || reservation.getStatus() != ReservationStatus.CONFIRMED
                || ticket.getStatus() != TicketStatus.CHECKED_IN || pass.getCheckin().getStatus() != CheckinStatus.COMPLETED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El billete no está disponible para embarcar");
        }
        ticket.board();
        entityManager.flush();

        var tickets = ticketRepository.findAllByReservationFlight_Reservation_Id(reservation.getId());
        var segments = reservationFlightRepository.findAllByReservation_Id(reservation.getId());
        for (var item : segments) {
            var segmentTickets = tickets.stream().filter(found -> Objects.equals(found.getReservationFlight().getId(), item.getId())).toList();
            if (item.getStatus() == ReservationFlightStatus.CONFIRMED && !segmentTickets.isEmpty()
                    && segmentTickets.stream().allMatch(found -> found.getStatus() == TicketStatus.BOARDED)) {
                item.completeConfirmed();
            }
        }
        if (!segments.isEmpty() && segments.stream().allMatch(item -> item.getStatus() == ReservationFlightStatus.COMPLETED)
                && !tickets.isEmpty() && tickets.stream().allMatch(item -> item.getStatus() == TicketStatus.BOARDED)) {
            reservation.completeConfirmed();
        }
        var passenger = ticket.getReservationPassenger();
        return new BoardingPassScanAdminResponse(ticket.getId(), passenger.getFirstName() + " " + passenger.getLastName(),
                ticket.getFlightSeat().getSeat().getSeatNumber(), ticket.getStatus());
    }
}

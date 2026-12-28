package com.ilicitan_airlines.backend.information.repository;

import com.ilicitan_airlines.backend.information.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    boolean existsByTicketNumber(String ticketNumber);

    @Query("SELECT t.reservationFlight.id FROM Ticket t WHERE t.reservationFlight.id IN :ids GROUP BY t.reservationFlight.id HAVING SUM(CASE WHEN t.status IN (com.ilicitan_airlines.backend.information.enums.TicketStatus.CHECKED_IN, com.ilicitan_airlines.backend.information.enums.TicketStatus.BOARDED) THEN 0 ELSE 1 END) = 0")
    List<Long> findCheckedInSegmentIds(@Param("ids") List<Long> segmentIds);

    List<Ticket> findAllByReservationFlight_Reservation_Id(Long reservationId);

    @EntityGraph(attributePaths = {"reservationPassenger", "flightSeat", "flightSeat.seat"})
    List<Ticket> findAllByReservationFlight_IdOrderByReservationPassenger_PassengerNumber(Long segmentId);

    @EntityGraph(attributePaths = {"reservationPassenger", "flightSeat", "flightSeat.seat"})
    List<Ticket> findAllByReservationFlight_Reservation_IdOrderByReservationPassenger_PassengerNumber(Long reservationId);

    @EntityGraph(attributePaths = {"reservationFlight", "reservationFlight.flight", "reservationPassenger"})
    Optional<Ticket> findByIdAndReservationFlight_Reservation_Id(Long id, Long reservationId);
}
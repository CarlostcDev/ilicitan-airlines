package com.ilicitan_airlines.backend.information.repository;

import com.ilicitan_airlines.backend.information.entity.BoardingPass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface BoardingPassRepository extends JpaRepository<BoardingPass, Long> {
    @EntityGraph(attributePaths = {"checkin", "checkin.ticket", "checkin.ticket.reservationPassenger", "checkin.ticket.flightSeat", "checkin.ticket.flightSeat.seat"})
    List<BoardingPass> findAllByCheckin_Ticket_ReservationFlight_Id(Long segmentId);

    Optional<BoardingPass> findByQrToken(String qrToken);

    @Query(value = """
            SELECT COALESCE(MAX(CAST(SUBSTRING(bp.qr_token, 53, 4) AS UNSIGNED)), 0)
            FROM boarding_pass bp JOIN checkin c ON c.id = bp.checkin_id JOIN ticket t ON t.id = c.ticket_id
            JOIN reservation_flight rf ON rf.id = t.reservation_flight_id
            WHERE rf.flight_id = :flightId AND LEFT(bp.qr_token, 2) = 'M1' AND CHAR_LENGTH(bp.qr_token) = 60
            """, nativeQuery = true)
    long findMaxSequence(@Param("flightId") Long flightId);

    List<BoardingPass> findAllByQrTokenStartingWithAndQrTokenEndingWith(String prefix, String suffix);

}
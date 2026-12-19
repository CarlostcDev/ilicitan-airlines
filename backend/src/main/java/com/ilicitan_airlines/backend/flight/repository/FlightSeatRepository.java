package com.ilicitan_airlines.backend.flight.repository;

import com.ilicitan_airlines.backend.flight.entity.FlightSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface FlightSeatRepository extends JpaRepository<FlightSeat, Long> {
    interface SeatMapRow {
        Long getId();
        Integer getSeatRow();
        String getSeatLetter();
        BigDecimal getPrice();
        Integer getAvailable();
    }

    @Query(value = """
            SELECT fs.id AS id, s.seat_row AS seatRow, s.seat_letter AS seatLetter, fs.extra_price AS price,
                   CASE
                       WHEN fs.status = 'AVAILABLE' AND NOT EXISTS (
                           SELECT 1 FROM ticket t JOIN reservation_flight rf ON rf.id = t.reservation_flight_id JOIN reservation r ON
                           r.id = rf.reservation_id WHERE t.flight_seat_id = fs.id AND t.status <> 'CANCELLED'
                           AND rf.status <> 'CANCELLED' AND r.status <> 'CANCELLED'
                       ) THEN 1
                       ELSE 0
                   END AS available
            FROM flight_seat fs JOIN seat s ON s.id = fs.seat_id JOIN cabin_class cc ON cc.id = s.cabin_class_id
            WHERE fs.flight_id = :flightId AND cc.code = :cabinClass ORDER BY s.seat_row, s.seat_letter
            """, nativeQuery = true)
    List<SeatMapRow> findSeatMap(
            @Param("flightId") Long flightId,
            @Param("cabinClass") String cabinClass
    );
}
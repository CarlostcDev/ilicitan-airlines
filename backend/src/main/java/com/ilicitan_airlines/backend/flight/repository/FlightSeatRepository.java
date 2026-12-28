package com.ilicitan_airlines.backend.flight.repository;

import com.ilicitan_airlines.backend.flight.entity.FlightSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface FlightSeatRepository extends JpaRepository<FlightSeat, Long> {
    interface SeatMapRow {
        Long getSeatId();
        Integer getSeatRow();
        String getSeatLetter();
        BigDecimal getPrice();
        Integer getAvailable();
    }

    @Query(value = """
            SELECT i.seat_id AS seatId, i.seat_row AS seatRow, i.seat_letter AS seatLetter,
                   i.extra_price AS price, IF(i.status = 'AVAILABLE' AND NOT i.occupied, 1, 0) AS available
            FROM flight_seat_inventory i JOIN cabin_class cc ON cc.id = i.cabin_class_id
            WHERE i.flight_id = :flightId AND cc.code = :cabinClass
            ORDER BY i.seat_row, i.seat_letter
            """, nativeQuery = true)
    List<SeatMapRow> findSeatMap(@Param("flightId") Long flightId, @Param("cabinClass") String cabinClass);
}

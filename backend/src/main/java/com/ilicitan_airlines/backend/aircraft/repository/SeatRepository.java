package com.ilicitan_airlines.backend.aircraft.repository;

import com.ilicitan_airlines.backend.aircraft.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SeatRepository extends JpaRepository<Seat, Long> {
    @Modifying(flushAutomatically = true)
    @Query(value = """
            INSERT INTO seat (aircraft_id, cabin_class_id, seat_row, seat_letter)
            WITH layout AS (
                SELECT cabin_class_id, seat_count, seat_letters,
                       COALESCE(SUM(CEIL(seat_count / CHAR_LENGTH(seat_letters))) OVER (
                           ORDER BY cabin_class_id DESC ROWS BETWEEN UNBOUNDED PRECEDING AND 1 PRECEDING
                       ), 0) AS prior_rows
                FROM aircraft_model_cabin WHERE aircraft_model_id = :modelId
            )
            SELECT :aircraftId, l.cabin_class_id, l.prior_rows + n.seq DIV CHAR_LENGTH(l.seat_letters) + 1,
                   SUBSTRING(l.seat_letters, MOD(n.seq, CHAR_LENGTH(l.seat_letters)) + 1, 1)
            FROM layout l JOIN seq_0_to_32766 n ON n.seq < l.seat_count
            ORDER BY l.prior_rows, n.seq
            """, nativeQuery = true)
    int generateSeats(@Param("aircraftId") Long aircraftId, @Param("modelId") Long modelId);

    @Modifying(flushAutomatically = true)
    @Query("DELETE FROM Seat s WHERE s.aircraft.id = :aircraftId")
    int deleteByAircraftId(@Param("aircraftId") Long aircraftId);
}

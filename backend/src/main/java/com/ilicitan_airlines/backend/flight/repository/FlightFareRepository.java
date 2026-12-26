package com.ilicitan_airlines.backend.flight.repository;

import com.ilicitan_airlines.backend.flight.entity.FlightFare;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface FlightFareRepository extends JpaRepository<FlightFare, Long> {
    interface FareAvailability {
        Long getId();
        Long getFlightId();
        String getFareCode();
        String getCabinClassCode();
        String getCabinClassName();
        Integer getAvailableSeats();
        BigDecimal getBasePrice();
        BigDecimal getBaggageAllowance();
        Integer getRefundable();
        Integer getChangeable();
    }

    @Query(value = """
            SELECT ff.id AS id,
                   ff.flight_id AS flightId,
                   ff.fare_code AS fareCode,
                   cc.code AS cabinClassCode,
                   cc.name AS cabinClassName,
                   ff.base_price AS basePrice,
                   ff.baggage_allowance_kg AS baggageAllowance,
                   IF(ff.refundable, 1, 0) AS refundable,
                   IF(ff.changeable, 1, 0) AS changeable,
                   GREATEST(0,
                       (
                           SELECT CAST(COUNT(*) AS SIGNED)
                           FROM flight_seat fs
                           JOIN seat s ON s.id = fs.seat_id
                           WHERE fs.flight_id = ff.flight_id
                           AND s.cabin_class_id = ff.cabin_class_id
                           AND fs.status = 'AVAILABLE'
                       ) - (
                           SELECT CAST(COUNT(*) AS SIGNED)
                           FROM reservation_flight rf
                           JOIN reservation r ON r.id = rf.reservation_id
                           JOIN reservation_passenger rp ON rp.reservation_id = r.id
                           JOIN flight_fare booked_fare ON booked_fare.id = rf.flight_fare_id
                           WHERE rf.flight_id = ff.flight_id
                           AND booked_fare.cabin_class_id = ff.cabin_class_id
                           AND rf.status IN ('PENDING', 'CONFIRMED')
                           AND r.status IN ('PENDING', 'CONFIRMED')
                           AND NOT EXISTS (
                               SELECT 1 FROM ticket t
                               WHERE t.reservation_flight_id = rf.id
                               AND t.reservation_passenger_id = rp.id
                               AND t.status = 'CANCELLED'
                           )
                       )
                   ) AS availableSeats
            FROM flight_fare ff
            JOIN cabin_class cc ON cc.id = ff.cabin_class_id
            WHERE ff.flight_id IN (:flightIds)
            AND cc.code = :cabinClass
            ORDER BY ff.base_price
            """, nativeQuery = true)
    List<FareAvailability> findAvailableFares(
            @Param("flightIds") List<Long> flightIds,
            @Param("cabinClass") String cabinClass
    );

    @Query("SELECT ff.flight.id FROM FlightFare ff WHERE ff.id = :id")
    Optional<Long> findFlightIdById(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ff FROM FlightFare ff WHERE ff.id = :id")
    Optional<FlightFare> findByIdForUpdate(@Param("id") Long id);
}
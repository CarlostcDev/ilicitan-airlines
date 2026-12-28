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
        String getCabinClassCode();
        String getCabinClassName();
        Integer getAvailableSeats();
        BigDecimal getBasePrice();
        BigDecimal getBaggageAllowance();
    }

    @Query(value = """
            SELECT ff.id AS id, ff.flight_id AS flightId, cc.code AS cabinClassCode,
                   cc.name AS cabinClassName, ff.base_price AS basePrice, ff.baggage_allowance_kg AS baggageAllowance,
                   GREATEST(0,
                       (SELECT CAST(COUNT(*) AS SIGNED) FROM seat s
                        WHERE s.aircraft_id = f.aircraft_id AND s.cabin_class_id = ff.cabin_class_id)
                       - (SELECT CAST(COUNT(*) AS SIGNED) FROM flight_seat fs JOIN seat s ON s.id = fs.seat_id
                          WHERE fs.flight_id = ff.flight_id AND s.cabin_class_id = ff.cabin_class_id AND fs.status = 'BLOCKED')
                       - (SELECT CAST(COUNT(*) AS SIGNED) FROM ticket t
                          JOIN reservation_flight rf ON rf.id = t.reservation_flight_id
                          WHERE rf.flight_fare_id = ff.id AND t.status <> 'CANCELLED')
                   ) AS availableSeats
            FROM flight_fare ff JOIN flight f ON f.id = ff.flight_id JOIN cabin_class cc ON cc.id = ff.cabin_class_id
            WHERE ff.flight_id IN (:flightIds) AND cc.code = :cabinClass
            ORDER BY ff.base_price
            """, nativeQuery = true)
    List<FareAvailability> findAvailableFares(@Param("flightIds") List<Long> flightIds, @Param("cabinClass") String cabinClass);

    @Query("SELECT ff.flight.id FROM FlightFare ff WHERE ff.id = :id")
    Optional<Long> findFlightIdById(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ff FROM FlightFare ff WHERE ff.id = :id")
    Optional<FlightFare> findByIdForUpdate(@Param("id") Long id);
}

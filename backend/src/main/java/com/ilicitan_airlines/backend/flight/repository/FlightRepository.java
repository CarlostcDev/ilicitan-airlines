package com.ilicitan_airlines.backend.flight.repository;

import com.ilicitan_airlines.backend.flight.entity.Flight;
import com.ilicitan_airlines.backend.flight.enums.FlightStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface FlightRepository extends JpaRepository<Flight, Long> {
    @Query("""
            SELECT f FROM Flight f
            JOIN FETCH f.origin
            JOIN FETCH f.destination
            WHERE f.origin.id = :originId
            AND f.destination.id = :destinationId
            AND f.scheduledDepartureUtc >= :startUtc
            AND f.scheduledDepartureUtc < :endUtc
            AND COALESCE(f.estimatedDepartureUtc, f.scheduledDepartureUtc) > :nowUtc
            AND f.status IN :statuses
            ORDER BY f.scheduledDepartureUtc
            """)
    List<Flight> searchFlights(
            @Param("originId") Long originId,
            @Param("destinationId") Long destinationId,
            @Param("startUtc") LocalDateTime startUtc,
            @Param("endUtc") LocalDateTime endUtc,
            @Param("nowUtc") LocalDateTime nowUtc,
            @Param("statuses") List<FlightStatus> statuses
    );
}
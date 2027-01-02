package com.ilicitan_airlines.backend.flight.repository;

import com.ilicitan_airlines.backend.flight.entity.Flight;
import com.ilicitan_airlines.backend.flight.enums.FlightStatus;
import com.ilicitan_airlines.backend.location.enums.AirportStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FlightRepository extends JpaRepository<Flight, Long> {
    boolean existsByAircraft_Id(Long aircraftId);

    boolean existsByAircraft_IdAndStatusIn(Long aircraftId, List<FlightStatus> statuses);

    @Query("""
            SELECT f FROM Flight f JOIN FETCH f.origin JOIN FETCH f.destination JOIN FETCH f.aircraft a JOIN FETCH a.aircraftModel
            WHERE f.origin.id = :originId AND f.destination.id = :destinationId
            AND f.scheduledDepartureUtc >= :startUtc AND f.scheduledDepartureUtc < :endUtc
            AND COALESCE(f.estimatedDepartureUtc, f.scheduledDepartureUtc) > :nowUtc AND f.status IN :statuses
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

    @Query("""
        SELECT f FROM Flight f JOIN FETCH f.origin JOIN FETCH f.destination d JOIN FETCH d.city c JOIN FETCH c.country
        WHERE f.origin.id = :originId AND d.status = :airportStatus AND f.scheduledDepartureUtc >= :startUtc
        AND f.scheduledDepartureUtc < :endUtc AND COALESCE(f.estimatedDepartureUtc, f.scheduledDepartureUtc) > :nowUtc
        AND f.status IN :statuses
        """)
    List<Flight> searchGlobalOutboundFlights(
            @Param("originId") Long originId,
            @Param("airportStatus") AirportStatus airportStatus,
            @Param("startUtc") LocalDateTime startUtc,
            @Param("endUtc") LocalDateTime endUtc,
            @Param("nowUtc") LocalDateTime nowUtc,
            @Param("statuses") List<FlightStatus> statuses
    );

    @Query("""
        SELECT f FROM Flight f JOIN FETCH f.origin JOIN FETCH f.destination
        WHERE f.destination.id = :originId AND f.origin.id IN :destinationIds AND f.scheduledDepartureUtc >= :startUtc
        AND f.scheduledDepartureUtc < :endUtc AND COALESCE(f.estimatedDepartureUtc, f.scheduledDepartureUtc) > :nowUtc
        AND f.status IN :statuses
        """)
    List<Flight> searchGlobalReturnFlights(
            @Param("originId") Long originId,
            @Param("destinationIds") List<Long> destinationIds,
            @Param("startUtc") LocalDateTime startUtc,
            @Param("endUtc") LocalDateTime endUtc,
            @Param("nowUtc") LocalDateTime nowUtc,
            @Param("statuses") List<FlightStatus> statuses
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM Flight f WHERE f.id = :id")
    Optional<Flight> findByIdForUpdate(@Param("id") Long id);

    @Query("""
        SELECT f FROM Flight f
        JOIN FETCH f.origin o
        JOIN FETCH o.city oc
        JOIN FETCH oc.country
        JOIN FETCH f.destination d
        JOIN FETCH d.city dc
        JOIN FETCH dc.country
        JOIN FETCH f.aircraft a
        JOIN FETCH a.aircraftModel
        WHERE f.flightIata = :flightIata
        AND f.scheduledDepartureUtc >= :startUtc
        AND f.scheduledDepartureUtc < :endUtc
        ORDER BY f.scheduledDepartureUtc
        """)
    List<Flight> findFlightStatusCandidates(
            @Param("flightIata") String flightIata,
            @Param("startUtc") LocalDateTime startUtc,
            @Param("endUtc") LocalDateTime endUtc
    );
}
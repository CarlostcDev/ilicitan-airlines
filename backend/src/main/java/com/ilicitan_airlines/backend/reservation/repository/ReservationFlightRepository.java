package com.ilicitan_airlines.backend.reservation.repository;

import com.ilicitan_airlines.backend.reservation.entity.ReservationFlight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.Optional;

import java.util.List;

public interface ReservationFlightRepository extends JpaRepository<ReservationFlight, Long> {
    List<ReservationFlight> findAllByReservation_Id(Long reservationId);

    @EntityGraph(attributePaths = {"flight", "flight.origin", "flight.destination", "flight.aircraft", "flightFare", "flightFare.cabinClass", "commercialFare"})
    List<ReservationFlight> findAllByReservation_IdOrderBySegmentNumber(Long reservationId);

    @EntityGraph(attributePaths = {"flight", "flight.origin", "flight.destination", "flight.aircraft", "flightFare", "flightFare.cabinClass", "commercialFare"})
    List<ReservationFlight> findAllByReservation_IdInOrderBySegmentNumber(List<Long> reservationIds);

    @EntityGraph(attributePaths = {"reservation", "flight", "flight.origin", "flight.destination", "flight.aircraft", "flightFare", "flightFare.cabinClass", "commercialFare"})
    Optional<ReservationFlight> findByIdAndReservation_Id(Long id, Long reservationId);
}
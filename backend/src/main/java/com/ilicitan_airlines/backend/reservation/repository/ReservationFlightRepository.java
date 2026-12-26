package com.ilicitan_airlines.backend.reservation.repository;

import com.ilicitan_airlines.backend.reservation.entity.ReservationFlight;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationFlightRepository extends JpaRepository<ReservationFlight, Long> {
    List<ReservationFlight> findAllByReservation_Id(Long reservationId);
}
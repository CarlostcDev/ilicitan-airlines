package com.ilicitan_airlines.backend.information.repository;

import com.ilicitan_airlines.backend.information.entity.Checkin;
import org.springframework.data.jpa.repository.JpaRepository;
import com.ilicitan_airlines.backend.information.enums.CheckinStatus;
import java.util.List;
import java.util.Optional;

public interface CheckinRepository extends JpaRepository<Checkin, Long> {
    Optional<Checkin> findByTicket_Id(Long ticketId);

    List<Checkin> findAllByTicket_IdIn(List<Long> ticketIds);

    boolean existsByTicket_ReservationFlight_Reservation_IdAndStatus(Long reservationId, CheckinStatus status);

}
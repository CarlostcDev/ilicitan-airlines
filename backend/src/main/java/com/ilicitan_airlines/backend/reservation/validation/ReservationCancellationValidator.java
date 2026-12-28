package com.ilicitan_airlines.backend.reservation.validation;

import com.ilicitan_airlines.backend.flight.enums.FlightStatus;
import com.ilicitan_airlines.backend.information.entity.Ticket;
import com.ilicitan_airlines.backend.information.enums.TicketStatus;
import com.ilicitan_airlines.backend.reservation.entity.Reservation;
import com.ilicitan_airlines.backend.reservation.entity.ReservationFlight;
import com.ilicitan_airlines.backend.reservation.enums.ReservationFlightStatus;
import com.ilicitan_airlines.backend.reservation.enums.ReservationStatus;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

public final class ReservationCancellationValidator {
    private ReservationCancellationValidator() {}

    public static boolean canCancel(Reservation reservation, List<ReservationFlight> segments, List<Ticket> tickets) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        return reservation.getStatus() == ReservationStatus.CONFIRMED && !segments.isEmpty() && !tickets.isEmpty()
                && tickets.stream().allMatch(ticket -> ticket.getStatus() == TicketStatus.CONFIRMED)
                && segments.stream().allMatch(segment -> {
                    var flight = segment.getFlight();
                    var departure = flight.getEstimatedDepartureUtc() != null ? flight.getEstimatedDepartureUtc() : flight.getScheduledDepartureUtc();
                    return segment.getStatus() == ReservationFlightStatus.CONFIRMED && flight.getStatus() != FlightStatus.DEPARTED
                            && flight.getStatus() != FlightStatus.ARRIVED && departure.isAfter(now);
                });
    }
}

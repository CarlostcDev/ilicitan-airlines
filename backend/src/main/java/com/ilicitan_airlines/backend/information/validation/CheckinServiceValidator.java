package com.ilicitan_airlines.backend.information.validation;

import com.ilicitan_airlines.backend.flight.enums.FlightStatus;
import com.ilicitan_airlines.backend.information.enums.TicketStatus;
import com.ilicitan_airlines.backend.reservation.entity.ReservationFlight;
import com.ilicitan_airlines.backend.reservation.enums.ReservationFlightStatus;
import com.ilicitan_airlines.backend.reservation.enums.ReservationStatus;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;

public final class CheckinServiceValidator {
    private CheckinServiceValidator() {}

    public static boolean canCheckIn(ReservationFlight segment, LocalDateTime now) {
        var flight = segment.getFlight();
        var departure = flight.getScheduledDepartureUtc();
        return segment.getReservation().getStatus() == ReservationStatus.CONFIRMED
                && segment.getStatus() == ReservationFlightStatus.CONFIRMED
                && (flight.getStatus() == FlightStatus.SCHEDULED || flight.getStatus() == FlightStatus.DELAYED)
                && !now.isBefore(departure.minusHours(48)) && now.isBefore(departure.minusHours(1));
    }

    public static void requireWindow(ReservationFlight segment, LocalDateTime now) {
        if (!canCheckIn(segment, now)) throw new ResponseStatusException(HttpStatus.CONFLICT,
                "El check-in está disponible desde 48 horas hasta 60 minutos antes de la salida programada");
    }

    public static boolean checkedIn(TicketStatus status) {
        return status == TicketStatus.CHECKED_IN || status == TicketStatus.BOARDED;
    }
}

package com.ilicitan_airlines.backend.information.mapper;

import com.ilicitan_airlines.backend.information.entity.Ticket;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.text.Normalizer;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.regex.Pattern;

public final class BcbpEncoder {
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern INVALID = Pattern.compile("[^A-Z0-9 ]+");
    private BcbpEncoder() {}

    public static String encode(Ticket ticket, long sequence) {
        var segment = ticket.getReservationFlight();
        var flight = segment.getFlight();
        var passenger = ticket.getReservationPassenger();
        var seat = ticket.getFlightSeat().getSeat();
        String surname = normalize(passenger.getLastName());
        String name = normalize(passenger.getFirstName());
        if (surname.isBlank() || name.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre de viaje debe poder representarse en caracteres latinos");
        int dayOfYear = flight.getScheduledDepartureUtc().atOffset(ZoneOffset.UTC)
                .atZoneSameInstant(ZoneId.of(flight.getOrigin().getTimezone())).getDayOfYear();
        int flightNumber = Integer.parseInt(flight.getFlightNumber());
        if (sequence < 1 || sequence > 9999 || seat.getSeatRow() > 999) throw new IllegalStateException("Límites del formato BCBP excedidos");
        String cabin = switch (segment.getFlightFare().getCabinClass().getCode()) {
            case "ECONOMY" -> "Y";
            case "PREMIUM" -> "W";
            case "BUSINESS" -> "J";
            case "FIRST" -> "F";
            default -> throw new IllegalStateException("Clase de cabina no compatible con BCBP");
        };
        String passengerName = surname.substring(0, Math.min(18, surname.length())) + "/" + name;
        String code = "M1" + field(passengerName, 20) + "E" + field(segment.getReservation().getBookingReference(), 7)
                + flight.getOrigin().getIataCode() + flight.getDestination().getIataCode() + field(flight.getAirlineCode(), 3)
                + String.format(Locale.ROOT, "%04d %03d", flightNumber, dayOfYear) + cabin
                + String.format(Locale.ROOT, "%03d%s%04d ", seat.getSeatRow(), seat.getSeatLetter(), sequence) + "100";
        if (code.length() != 60) throw new IllegalStateException("Longitud BCBP inválida");
        return code;
    }

    private static String normalize(String value) {
        return INVALID.matcher(MARKS.matcher(Normalizer.normalize(value, Normalizer.Form.NFD)).replaceAll("")
                .toUpperCase(Locale.ROOT)).replaceAll("").trim();
    }

    private static String field(String value, int width) {
        String truncated = value.length() > width ? value.substring(0, width) : value;
        return truncated + " ".repeat(width - truncated.length());
    }
}

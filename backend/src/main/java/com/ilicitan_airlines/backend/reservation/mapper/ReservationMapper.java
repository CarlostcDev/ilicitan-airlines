package com.ilicitan_airlines.backend.reservation.mapper;

import com.ilicitan_airlines.backend.information.dto.user.response.BookedBaggageResponse;
import com.ilicitan_airlines.backend.information.dto.user.response.TicketResponse;
import com.ilicitan_airlines.backend.information.entity.Baggage;
import com.ilicitan_airlines.backend.information.entity.Ticket;
import com.ilicitan_airlines.backend.reservation.dto.user.response.*;
import com.ilicitan_airlines.backend.reservation.entity.*;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

public final class ReservationMapper {
    private ReservationMapper() {}

    public static ReservationSummaryResponse toSummary(Reservation reservation, List<ReservationFlightResponse> flights) {
        return new ReservationSummaryResponse(reservation.getId(), reservation.getBookingReference(), reservation.getStatus(),
                reservation.getTotalAmount(), utc(reservation.getCreatedAt()), flights);
    }

    public static ReservationFlightResponse toFlight(ReservationFlight segment, boolean checkedIn) {
        var flight = segment.getFlight();
        var fare = segment.getCommercialFare();
        var departure = flight.getScheduledDepartureUtc();
        return new ReservationFlightResponse(segment.getId(), segment.getSegmentNumber(), segment.getStatus(), flight.getId(),
                flight.getFlightIata(), flight.getOrigin().getIataCode(), flight.getDestination().getIataCode(),
                flight.getOrigin().getTimezone(), flight.getDestination().getTimezone(), utc(departure), utc(flight.getScheduledArrivalUtc()),
                utc(flight.getEstimatedDepartureUtc()), utc(flight.getEstimatedArrivalUtc()), flight.getStatus(),
                segment.getFlightFare().getCabinClass().getCode(), fare.getCode(), fare.getRefundable(), fare.getChangeable(),
                flight.getAircraft().getStarlink() && fare.getStarlink(), fare.getFreeSeatSelection(), fare.getFreeMeal(),
                segment.getFlightFare().getBaggageAllowance(), segment.getPriceAmount(), utc(departure.minusHours(48)), utc(departure.minusHours(1)), checkedIn);
    }

    public static ReservationPassengerResponse toPassenger(ReservationPassenger passenger) {
        return new ReservationPassengerResponse(passenger.getId(), passenger.getPassengerNumber(), passenger.getFirstName(), passenger.getLastName());
    }

    public static TicketResponse toTicket(Ticket ticket, List<Baggage> baggages) {
        return new TicketResponse(ticket.getId(), ticket.getReservationFlight().getId(), ticket.getReservationPassenger().getId(),
                ticket.getTicketNumber(), ticket.getStatus(), ticket.getFlightSeat() == null ? null : ticket.getFlightSeat().getSeat().getSeatNumber(),
                ticket.getBaseFare(), ticket.getTaxes(), ticket.getSeatSelectionPrice(), baggages.stream()
                .map(baggage -> new BookedBaggageResponse(baggage.getBaggageOption().getId(), baggage.getBaggageOption().getName(),
                        baggage.getBaggageOption().getType(), baggage.getQuantity(), baggage.getWeight(), baggage.getUnitPrice())).toList());
    }

    public static OffsetDateTime utc(LocalDateTime value) {
        return value == null ? null : value.atOffset(ZoneOffset.UTC);
    }
}

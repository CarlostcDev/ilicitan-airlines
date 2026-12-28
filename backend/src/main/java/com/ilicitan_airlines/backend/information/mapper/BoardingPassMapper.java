package com.ilicitan_airlines.backend.information.mapper;

import com.ilicitan_airlines.backend.information.dto.user.response.BoardingPassResponse;
import com.ilicitan_airlines.backend.information.entity.BoardingPass;
import com.ilicitan_airlines.backend.reservation.mapper.ReservationMapper;

public final class BoardingPassMapper {
    private BoardingPassMapper() {}

    public static BoardingPassResponse toResponse(BoardingPass pass) {
        var ticket = pass.getCheckin().getTicket();
        var passenger = ticket.getReservationPassenger();
        var segment = ticket.getReservationFlight();
        var flight = segment.getFlight();
        return new BoardingPassResponse(pass.getId(), ticket.getId(), passenger.getFirstName() + " " + passenger.getLastName(),
                segment.getReservation().getBookingReference(), flight.getId(), flight.getFlightIata(), flight.getOrigin().getIataCode(),
                flight.getDestination().getIataCode(), ReservationMapper.utc(flight.getScheduledDepartureUtc()), segment.getFlightFare().getCabinClass().getCode(),
                ticket.getFlightSeat().getSeat().getSeatNumber(), pass.getQrToken(), pass.getTerminal(), pass.getGate(), pass.getBoardingGroup(),
                pass.getBoardingZone(), ticket.getStatus(), ReservationMapper.utc(pass.getIssuedAt()));
    }
}

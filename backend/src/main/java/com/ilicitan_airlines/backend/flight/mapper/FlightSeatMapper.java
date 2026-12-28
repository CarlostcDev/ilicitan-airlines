package com.ilicitan_airlines.backend.flight.mapper;

import com.ilicitan_airlines.backend.flight.dto.user.response.FlightSeatResponse;
import com.ilicitan_airlines.backend.flight.entity.CommercialFare;
import com.ilicitan_airlines.backend.flight.repository.FlightSeatRepository;

public final class FlightSeatMapper {
    private FlightSeatMapper() {}

    public static FlightSeatResponse toFlightSeatResponse(FlightSeatRepository.SeatMapRow row, CommercialFare fare) {
        return new FlightSeatResponse(row.getSeatId(), row.getSeatRow(), row.getSeatLetter().charAt(0),
                row.getSeatRow() + row.getSeatLetter(), fare.seatPrice(row.getPrice()), row.getAvailable() == 1);
    }
}

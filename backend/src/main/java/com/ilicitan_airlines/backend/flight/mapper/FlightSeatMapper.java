package com.ilicitan_airlines.backend.flight.mapper;

import com.ilicitan_airlines.backend.flight.dto.user.response.FlightSeatResponse;
import com.ilicitan_airlines.backend.flight.repository.FlightSeatRepository;

public class FlightSeatMapper {
    public static FlightSeatResponse toFlightSeatResponse(FlightSeatRepository.SeatMapRow row) {
        return new FlightSeatResponse(
                row.getId(),
                row.getSeatRow(),
                row.getSeatLetter().charAt(0),
                row.getSeatRow() + row.getSeatLetter()
        );
    }
}

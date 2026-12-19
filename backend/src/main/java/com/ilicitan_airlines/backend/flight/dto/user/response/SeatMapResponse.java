package com.ilicitan_airlines.backend.flight.dto.user.response;

import java.math.BigDecimal;
import java.util.List;

public record SeatMapResponse(
        BigDecimal price,
        Integer minRow,
        Integer maxRow,
        Character maxColumn,
        List<FlightSeatResponse> seats
) {}
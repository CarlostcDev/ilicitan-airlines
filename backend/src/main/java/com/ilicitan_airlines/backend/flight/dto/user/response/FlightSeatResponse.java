package com.ilicitan_airlines.backend.flight.dto.user.response;

import com.ilicitan_airlines.backend.aircraft.entity.Seat;
import com.ilicitan_airlines.backend.flight.enums.FlightSeatStatus;

import java.math.BigDecimal;

public record FlightSeatResponse(
        Long id,

        Seat seat,

        FlightSeatStatus status,

        BigDecimal extraPrice,
) {}
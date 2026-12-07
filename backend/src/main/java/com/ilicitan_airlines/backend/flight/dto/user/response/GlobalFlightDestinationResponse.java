package com.ilicitan_airlines.backend.flight.dto.user.response;

import com.ilicitan_airlines.backend.location.dto.user.response.AirportUserResponse;

import java.math.BigDecimal;

public record GlobalFlightDestinationResponse(
        AirportUserResponse airport,
        BigDecimal cheapestPrice
) {}
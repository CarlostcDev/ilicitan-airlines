package com.ilicitan_airlines.backend.flight.dto.user.response;

public record FlightSeatResponse(
        Long id,
        Integer number,
        Character letter,
        String value
) {}
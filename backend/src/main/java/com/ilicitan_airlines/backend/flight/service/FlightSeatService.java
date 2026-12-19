package com.ilicitan_airlines.backend.flight.service;

import com.ilicitan_airlines.backend.flight.dto.user.response.FlightSeatResponse;
import com.ilicitan_airlines.backend.flight.dto.user.response.SeatMapResponse;
import com.ilicitan_airlines.backend.flight.mapper.FlightSeatMapper;
import com.ilicitan_airlines.backend.flight.repository.FlightSeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FlightSeatService {
    private final FlightSeatRepository flightSeatRepository;

    @Transactional(readOnly = true)
    public SeatMapResponse getSeatMap(Long flightId, String cabinClass) {
        List<FlightSeatRepository.SeatMapRow> rows = flightSeatRepository.findSeatMap(flightId, cabinClass);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se ha encontrado el mapa de asientos");
        }
        BigDecimal price = rows.getFirst().getPrice();
        if (rows.stream().anyMatch(row -> row.getPrice().compareTo(price) != 0)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Los asientos de la clase tienen precios diferentes");
        }
        Integer minRow = rows.getFirst().getSeatRow();
        Integer maxRow = rows.getLast().getSeatRow();
        Character maxColumn = rows.stream()
                .map(FlightSeatRepository.SeatMapRow::getSeatLetter)
                .max(Comparator.naturalOrder())
                .orElseThrow()
                .charAt(0);
        List<FlightSeatResponse> seats = rows.stream()
                .filter(row -> row.getAvailable() == 1)
                .map(FlightSeatMapper::toFlightSeatResponse)
                .toList();
        return new SeatMapResponse(price, minRow, maxRow, maxColumn, seats);
    }
}
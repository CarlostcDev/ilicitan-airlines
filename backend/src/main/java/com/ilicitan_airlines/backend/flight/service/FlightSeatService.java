package com.ilicitan_airlines.backend.flight.service;

import com.ilicitan_airlines.backend.flight.dto.user.response.SeatMapResponse;
import com.ilicitan_airlines.backend.flight.entity.FlightSeat;
import com.ilicitan_airlines.backend.flight.mapper.FlightSeatMapper;
import com.ilicitan_airlines.backend.flight.repository.FlightSeatRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceException;
import java.sql.SQLException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Comparator;

@Service
@RequiredArgsConstructor
public class FlightSeatService {
    private final FlightSeatRepository flightSeatRepository;
    private final CommercialFareService commercialFareService;
    private final EntityManager entityManager;

    @Transactional(readOnly = true)
    public SeatMapResponse getSeatMap(Long flightId, String cabinClass, Long commercialFareId) {
        var fare = commercialFareService.getById(commercialFareId);
        var rows = flightSeatRepository.findSeatMap(flightId, cabinClass);
        if (rows.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se ha encontrado el mapa de asientos");

        char maxColumn = rows.stream().map(FlightSeatRepository.SeatMapRow::getSeatLetter)
                .max(Comparator.naturalOrder()).orElseThrow().charAt(0);
        return new SeatMapResponse(rows.getFirst().getSeatRow(), rows.getLast().getSeatRow(), maxColumn,
                rows.stream().map(row -> FlightSeatMapper.toFlightSeatResponse(row, fare)).toList());
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public FlightSeat materializeSeat(Long flightId, Long seatId) {
        var procedure = entityManager.createStoredProcedureQuery("materialize_flight_seat")
                .registerStoredProcedureParameter(1, Long.class, ParameterMode.IN)
                .registerStoredProcedureParameter(2, Long.class, ParameterMode.IN)
                .registerStoredProcedureParameter(3, Long.class, ParameterMode.OUT)
                .setParameter(1, flightId).setParameter(2, seatId);
        try {
            procedure.execute();
        } catch (PersistenceException e) {
            for (Throwable cause = e; cause != null; cause = cause.getCause()) {
                if (cause instanceof SQLException sql && ("45000".equals(sql.getSQLState()) || "23000".equals(sql.getSQLState()))) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "El asiento seleccionado ya no está disponible", e);
                }
            }
            throw e;
        }
        Long id = ((Number) procedure.getOutputParameterValue(3)).longValue();
        return flightSeatRepository.getReferenceById(id);
    }
}

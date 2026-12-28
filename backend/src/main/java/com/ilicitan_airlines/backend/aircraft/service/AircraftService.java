package com.ilicitan_airlines.backend.aircraft.service;

import com.ilicitan_airlines.backend.aircraft.dto.admin.request.AircraftCreateAdminRequest;
import com.ilicitan_airlines.backend.aircraft.dto.admin.request.AircraftUpdateAdminRequest;
import com.ilicitan_airlines.backend.aircraft.dto.admin.response.AircraftAdminResponse;
import com.ilicitan_airlines.backend.aircraft.entity.Aircraft;
import com.ilicitan_airlines.backend.aircraft.entity.AircraftModel;
import com.ilicitan_airlines.backend.aircraft.enums.AircraftStatus;
import com.ilicitan_airlines.backend.aircraft.mapper.AircraftMapper;
import com.ilicitan_airlines.backend.aircraft.repository.AircraftModelCabinRepository;
import com.ilicitan_airlines.backend.aircraft.repository.AircraftModelRepository;
import com.ilicitan_airlines.backend.aircraft.repository.AircraftRepository;
import com.ilicitan_airlines.backend.aircraft.repository.SeatRepository;
import com.ilicitan_airlines.backend.flight.enums.FlightStatus;
import com.ilicitan_airlines.backend.flight.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AircraftService {
    private final AircraftRepository aircraftRepository;
    private final AircraftModelRepository aircraftModelRepository;
    private final AircraftModelCabinRepository aircraftModelCabinRepository;
    private final SeatRepository seatRepository;
    private final FlightRepository flightRepository;

    @Transactional(readOnly = true)
    public List<AircraftAdminResponse> getAllAircrafts() {
        return aircraftRepository.findAll().stream().map(AircraftMapper::toAdminResponse).toList();
    }

    @Transactional(readOnly = true)
    public AircraftAdminResponse getAircraftById(Long id) {
        return AircraftMapper.toAdminResponse(aircraftRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Avión no encontrado")));
    }

    @Transactional
    public AircraftAdminResponse createAircraft(AircraftCreateAdminRequest request) {
        AircraftModel model = getModel(request.aircraftModelId());
        validateLayout(model);
        Aircraft aircraft = aircraftRepository.saveAndFlush(Aircraft.builder()
                .aircraftModel(model)
                .registration(request.registration())
                .serialNumber(request.serialNumber())
                .starlink(request.starlink())
                .status(request.status())
                .build());
        generateSeats(aircraft);
        return AircraftMapper.toAdminResponse(aircraft);
    }

    @Transactional
    public void updateAircraft(Long id, AircraftUpdateAdminRequest request) {
        Aircraft aircraft = lockAircraft(id);
        AircraftModel model = request.aircraftModelId() != null ? getModel(request.aircraftModelId()) : null;
        boolean modelChanged = model != null && !Objects.equals(model.getId(), aircraft.getAircraftModel().getId());
        if (modelChanged) {
            requireNoFlights(id);
            validateLayout(model);
            seatRepository.deleteByAircraftId(id);
        }
        if (request.status() != null && request.status() != AircraftStatus.ACTIVE
                && flightRepository.existsByAircraft_IdAndStatusIn(id, List.of(FlightStatus.SCHEDULED, FlightStatus.DELAYED,
                FlightStatus.BOARDING, FlightStatus.DEPARTED))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El avión tiene vuelos activos asignados");
        }
        aircraft.updateAircraft(model, request.registration(), request.serialNumber(), request.starlink(), request.status());
        if (modelChanged) generateSeats(aircraft);
    }

    @Transactional
    public void deleteAircraft(Long id) {
        Aircraft aircraft = lockAircraft(id);
        requireNoFlights(id);
        seatRepository.deleteByAircraftId(id);
        aircraftRepository.delete(aircraft);
    }

    private Aircraft lockAircraft(Long id) {
        return aircraftRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Avión no encontrado"));
    }

    private AircraftModel getModel(Long id) {
        return aircraftModelRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Modelo de avión no encontrado"));
    }

    private void requireNoFlights(Long id) {
        if (flightRepository.existsByAircraft_Id(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El avión tiene vuelos registrados");
        }
    }

    private void validateLayout(AircraftModel model) {
        var layout = aircraftModelCabinRepository.findAllById_AircraftModelId(model.getId());
        int seats = layout.stream().mapToInt(cabin -> cabin.getSeatCount()).sum();
        if (seats != model.getCapacity() || layout.stream().anyMatch(cabin -> cabin.getSeatLetters().chars().distinct().count() != cabin.getSeatLetters().length())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La distribución de cabinas del modelo no es válida");
        }
    }

    private void generateSeats(Aircraft aircraft) {
        int seats = seatRepository.generateSeats(aircraft.getId(), aircraft.getAircraftModel().getId());
        if (seats != aircraft.getAircraftModel().getCapacity()) {
            throw new IllegalStateException("La generación de asientos no coincide con la capacidad del avión");
        }
    }
}

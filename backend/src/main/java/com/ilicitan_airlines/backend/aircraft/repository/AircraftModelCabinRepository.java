package com.ilicitan_airlines.backend.aircraft.repository;

import com.ilicitan_airlines.backend.aircraft.entity.AircraftModelCabin;
import com.ilicitan_airlines.backend.aircraft.entity.AircraftModelCabinId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AircraftModelCabinRepository extends JpaRepository<AircraftModelCabin, AircraftModelCabinId> {
    List<AircraftModelCabin> findAllById_AircraftModelId(Long aircraftModelId);
}

package com.ilicitan_airlines.backend.location.service;

import com.ilicitan_airlines.backend.location.dto.user.response.AirportUserResponse;
import com.ilicitan_airlines.backend.location.repository.AirportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AirportService {
    private final AirportRepository airportRepository;

    public List<AirportUserResponse> findAllActiveDepartureAirports() {
        return airportRepository.findAllActiveDepartureAirports();
    }

    public List<AirportUserResponse> findAllActiveArrivalAirports(Long id) {
        return airportRepository.findAllActiveArrivalAirports(id);
    }
}
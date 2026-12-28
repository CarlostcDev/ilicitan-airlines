package com.ilicitan_airlines.backend.flight.service;

import com.ilicitan_airlines.backend.flight.entity.CommercialFare;
import com.ilicitan_airlines.backend.flight.repository.CommercialFareRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommercialFareService {
    private final CommercialFareRepository commercialFareRepository;

    public List<CommercialFare> getAll() {
        return commercialFareRepository.findAllByOrderBySurchargeAscIdAsc();
    }

    public CommercialFare getById(Long id) {
        return commercialFareRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarifa comercial no encontrada"));
    }
}

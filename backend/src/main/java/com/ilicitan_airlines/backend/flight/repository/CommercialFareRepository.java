package com.ilicitan_airlines.backend.flight.repository;

import com.ilicitan_airlines.backend.flight.entity.CommercialFare;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CommercialFareRepository extends JpaRepository<CommercialFare, Long> {
    List<CommercialFare> findAllByOrderBySurchargeAscIdAsc();
}

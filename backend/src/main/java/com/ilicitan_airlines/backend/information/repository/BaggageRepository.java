package com.ilicitan_airlines.backend.information.repository;

import com.ilicitan_airlines.backend.information.entity.Baggage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;

public interface BaggageRepository extends JpaRepository<Baggage, Long> {
    @EntityGraph(attributePaths = "baggageOption")
    List<Baggage> findAllByTicket_IdIn(List<Long> ticketIds);

}
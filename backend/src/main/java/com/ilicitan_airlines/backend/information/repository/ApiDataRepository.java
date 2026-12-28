package com.ilicitan_airlines.backend.information.repository;

import com.ilicitan_airlines.backend.information.entity.ApiData;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ApiDataRepository extends JpaRepository<ApiData, Long> {
    Optional<ApiData> findByTicket_Id(Long ticketId);

    List<ApiData> findAllByTicket_IdIn(List<Long> ticketIds);

}
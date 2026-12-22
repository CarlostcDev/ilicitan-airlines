package com.ilicitan_airlines.backend.identify.repository;

import com.ilicitan_airlines.backend.identify.entity.UserPassenger;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserPassengerRepository extends JpaRepository<UserPassenger, Long> {
    List<UserPassenger> findAllByUserAccount_IdOrderBySelfDescIdAsc(Long userId);

    Optional<UserPassenger> findByIdAndUserAccount_Id(Long id, Long userId);

    Optional<UserPassenger> findByUserAccount_IdAndSelfTrue(Long userId);

    boolean existsByUserAccount_IdAndSelfTrue(Long userId);
}
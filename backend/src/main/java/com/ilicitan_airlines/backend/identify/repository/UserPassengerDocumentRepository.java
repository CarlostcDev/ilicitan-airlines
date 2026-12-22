package com.ilicitan_airlines.backend.identify.repository;

import com.ilicitan_airlines.backend.identify.entity.UserPassengerDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserPassengerDocumentRepository extends JpaRepository<UserPassengerDocument, Long> {
    List<UserPassengerDocument> findAllByUserPassenger_IdAndUserPassenger_UserAccount_IdOrderByIdAsc(Long passengerId, Long userId);

    Optional<UserPassengerDocument> findByIdAndUserPassenger_IdAndUserPassenger_UserAccount_Id(Long id, Long passengerId, Long userId);
}
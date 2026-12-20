package com.ilicitan_airlines.backend.identify.repository;

import com.ilicitan_airlines.backend.identify.entity.AuthEmailVerification;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface AuthEmailVerificationRepository extends JpaRepository<AuthEmailVerification, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AuthEmailVerification> findByEmailIgnoreCase(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AuthEmailVerification> findByTokenHash(byte[] tokenHash);
}
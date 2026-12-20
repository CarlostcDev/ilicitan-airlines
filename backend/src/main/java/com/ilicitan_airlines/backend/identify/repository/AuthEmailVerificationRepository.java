package com.ilicitan_airlines.backend.identify.repository;

import com.ilicitan_airlines.backend.identify.entity.AuthEmailVerification;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface AuthEmailVerificationRepository extends JpaRepository<AuthEmailVerification, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AuthEmailVerification> findByEmailIgnoreCase(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AuthEmailVerification> findByTokenHash(byte[] tokenHash);

    @Modifying
    @Query("DELETE FROM AuthEmailVerification v WHERE v.expiresAt <= :now")
    int deleteExpired(@Param("now") LocalDateTime now);
}
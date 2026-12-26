package com.ilicitan_airlines.backend.identify.repository;

import com.ilicitan_airlines.backend.identify.entity.AuthPasswordReset;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface AuthPasswordResetRepository extends JpaRepository<AuthPasswordReset, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AuthPasswordReset> findByUserAccount_Id(Long userId);

    @Modifying
    @Query("DELETE FROM AuthPasswordReset r WHERE r.expiresAt <= :now")
    void deleteExpired(@Param("now") LocalDateTime now);

    @Modifying
    @Query("DELETE FROM AuthPasswordReset r WHERE r.userAccount.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
package com.ilicitan_airlines.backend.identify.repository;

import com.ilicitan_airlines.backend.identify.entity.AuthSession;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AuthSessionRepository extends JpaRepository<AuthSession, Long> {
    @Query("SELECT s.userAccount.id FROM AuthSession s WHERE s.refreshTokenHash = :hash")
    Optional<Long> findUserIdByRefreshTokenHash(@Param("hash") byte[] hash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AuthSession> findByRefreshTokenHash(byte[] refreshTokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<AuthSession> findAllByFamilyIdAndRevokedAtIsNull(UUID familyId);

    List<AuthSession> findAllByUserAccount_IdAndRevokedAtIsNull(Long userId);
}
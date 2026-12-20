package com.ilicitan_airlines.backend.identify.repository;

import com.ilicitan_airlines.backend.identify.entity.AuthSession;
import com.ilicitan_airlines.backend.identify.enums.UserAccountStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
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

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<AuthSession> findAllByUserAccount_IdAndRevokedAtIsNull(Long userId);

    @Query("""
        SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM AuthSession s
        JOIN s.userAccount u JOIN u.role r WHERE s.familyId = :familyId
        AND u.id = :userId AND u.status = :status AND u.emailVerifiedAt IS NOT NULL
        AND r.code = :role AND s.revokedAt IS NULL AND s.expiresAt > :now
    """)
    boolean existsActiveSession(
            @Param("familyId") UUID familyId,
            @Param("userId") Long userId,
            @Param("status") UserAccountStatus status,
            @Param("role") String role,
            @Param("now") LocalDateTime now
    );
}
package com.ilicitan_airlines.backend.identify.repository;

import com.ilicitan_airlines.backend.identify.entity.AuthOAuthChallenge;
import com.ilicitan_airlines.backend.identify.enums.AuthAccountProvider;
import com.ilicitan_airlines.backend.identify.enums.AuthSessionClientType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface AuthOAuthChallengeRepository extends JpaRepository<AuthOAuthChallenge, Long> {
    @Modifying
    @Query("""
        DELETE FROM AuthOAuthChallenge c WHERE c.nonceHash = :nonceHash
        AND c.provider = :provider AND c.clientType = :clientType AND c.expiresAt > :now
    """)
    int consume(
            @Param("nonceHash") byte[] nonceHash,
            @Param("provider") AuthAccountProvider provider,
            @Param("clientType") AuthSessionClientType clientType,
            @Param("now") LocalDateTime now
    );

    @Modifying
    @Query("DELETE FROM AuthOAuthChallenge c WHERE c.expiresAt <= :now")
    int deleteExpired(@Param("now") LocalDateTime now);
}
package com.ilicitan_airlines.backend.identify.entity;

import com.ilicitan_airlines.backend.identify.enums.AuthSessionClientType;
import com.ilicitan_airlines.backend.identify.enums.AuthSessionRevocationReason;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Table(name = "auth_session")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AuthSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private UserAccount userAccount;

    @NotNull
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "family_id", nullable = false, updatable = false, length = 16, columnDefinition = "BINARY(16)")
    private UUID familyId;

    @NotNull
    @Size(min = 32, max = 32)
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "refresh_token_hash", nullable = false, updatable = false, length = 32, columnDefinition = "BINARY(32)")
    private byte[] refreshTokenHash;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "client_type", nullable = false, updatable = false)
    private AuthSessionClientType clientType;

    @NotNull
    @Column(name = "expires_at", nullable = false, updatable = false)
    private LocalDateTime expiresAt;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "revocation_reason")
    private AuthSessionRevocationReason revocationReason;

    @Column(name = "created_at", insertable = false, updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false, nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public AuthSession(UserAccount userAccount, UUID familyId, byte[] refreshTokenHash, AuthSessionClientType clientType, LocalDateTime expiresAt) {
        this.userAccount = userAccount;
        this.familyId = familyId;
        this.refreshTokenHash = refreshTokenHash;
        this.clientType = clientType;
        this.expiresAt = expiresAt;
    }

    public boolean isActive(LocalDateTime now) {
        return revokedAt == null && expiresAt.isAfter(now);
    }

    public void revoke(LocalDateTime revokedAt, AuthSessionRevocationReason revocationReason) {
        if (this.revokedAt != null) return;
        if (revokedAt == null || revocationReason == null) {
            throw new IllegalArgumentException("La revocación requiere una fecha y un motivo");
        }
        this.revokedAt = revokedAt;
        this.revocationReason = revocationReason;
    }
}
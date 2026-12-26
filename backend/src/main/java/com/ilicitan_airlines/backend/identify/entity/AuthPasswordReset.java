package com.ilicitan_airlines.backend.identify.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Getter
@Table(name = "auth_password_reset")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AuthPasswordReset {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false, unique = true)
    private UserAccount userAccount;

    @NotNull
    @Size(min = 32, max = 32)
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "code_hash", nullable = false, length = 32, columnDefinition = "BINARY(32)")
    private byte[] codeHash;

    @PositiveOrZero
    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts;

    @NotNull
    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt;

    @NotNull
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "consumed_at")
    private LocalDateTime consumedAt;

    @Column(name = "created_at", insertable = false, updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false, nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public AuthPasswordReset(UserAccount userAccount, byte[] codeHash, LocalDateTime sentAt, LocalDateTime expiresAt) {
        this.userAccount = userAccount;
        this.codeHash = codeHash;
        this.sentAt = sentAt;
        this.expiresAt = expiresAt;
    }

    public boolean isActive(LocalDateTime now, int maxAttempts) {
        return consumedAt == null && expiresAt.isAfter(now) && failedAttempts < maxAttempts;
    }

    public void renew(byte[] codeHash, LocalDateTime sentAt, LocalDateTime expiresAt) {
        this.codeHash = codeHash;
        this.sentAt = sentAt;
        this.expiresAt = expiresAt;
        this.consumedAt = null;
        this.failedAttempts = 0;
    }

    public void registerFailure() {
        this.failedAttempts++;
    }

    public void consume(LocalDateTime now, int maxAttempts) {
        if (!isActive(now, maxAttempts)) throw new IllegalStateException("Código de recuperación inválido");
        this.consumedAt = now;
    }
}
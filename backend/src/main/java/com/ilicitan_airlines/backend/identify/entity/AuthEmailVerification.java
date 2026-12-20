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
@Table(name = "auth_email_verification")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AuthEmailVerification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Email
    @NotBlank
    @Size(max = 255)
    @Column(name = "email", nullable = false, updatable = false, length = 255)
    private String email;

    @NotNull
    @Size(min = 32, max = 32)
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "token_hash", nullable = false, length = 32, columnDefinition = "BINARY(32)")
    private byte[] tokenHash;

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
    public AuthEmailVerification(String email, byte[] tokenHash, LocalDateTime expiresAt) {
        this.email = email;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
    }

    public boolean isActive(LocalDateTime now) {
        return consumedAt == null && expiresAt.isAfter(now);
    }

    public void renew(byte[] tokenHash, LocalDateTime expiresAt) {
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
        this.consumedAt = null;
    }

    public void consume(LocalDateTime now) {
        if (!isActive(now)) throw new IllegalStateException("Token de verificación inválido");
        this.consumedAt = now;
    }
}
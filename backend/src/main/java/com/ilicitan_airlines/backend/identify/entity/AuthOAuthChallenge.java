package com.ilicitan_airlines.backend.identify.entity;

import com.ilicitan_airlines.backend.identify.enums.AuthAccountProvider;
import com.ilicitan_airlines.backend.identify.enums.AuthSessionClientType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Getter
@Table(name = "auth_oauth_challenge")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AuthOAuthChallenge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Size(min = 32, max = 32)
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "nonce_hash", nullable = false, updatable = false, length = 32, columnDefinition = "BINARY(32)")
    private byte[] nonceHash;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false, updatable = false)
    private AuthAccountProvider provider;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "client_type", nullable = false, updatable = false)
    private AuthSessionClientType clientType;

    @NotNull
    @Column(name = "expires_at", nullable = false, updatable = false)
    private LocalDateTime expiresAt;

    @Column(name = "created_at", insertable = false, updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @Builder
    public AuthOAuthChallenge(byte[] nonceHash, AuthAccountProvider provider, AuthSessionClientType clientType, LocalDateTime expiresAt) {
        if (provider == AuthAccountProvider.EMAIL) {
            throw new IllegalArgumentException("El proveedor no admite desafíos OAuth");
        }
        this.nonceHash = nonceHash;
        this.provider = provider;
        this.clientType = clientType;
        this.expiresAt = expiresAt;
    }
}
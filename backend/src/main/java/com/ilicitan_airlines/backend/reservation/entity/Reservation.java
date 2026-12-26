package com.ilicitan_airlines.backend.reservation.entity;

import com.ilicitan_airlines.backend.identify.entity.UserAccount;
import com.ilicitan_airlines.backend.reservation.enums.ReservationStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;

@Entity
@Getter
@Table(name = "reservation")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserAccount userAccount;

    @NotBlank
    @Pattern(regexp = "[0-9A-Z]{6}")
    @Column(name = "booking_reference", nullable = false, length = 6)
    private String bookingReference;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReservationStatus status;

    @NotBlank
    @Email
    @Size(max = 255)
    @Column(name = "contact_email", nullable = false)
    private String contactEmail;

    @Pattern(regexp = "^\\+?[0-9 ()-]{7,30}$")
    @Column(name = "contact_phone", length = 30)
    private String contactPhone;

    @NotNull
    @PositiveOrZero
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @NotNull
    @Pattern(regexp = "[A-Z]{3}")
    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Size(min = 32, max = 32)
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "checkout_token_hash", unique = true, updatable = false, length = 32, columnDefinition = "BINARY(32)")
    private byte[] checkoutTokenHash;

    @Column(name = "checkout_expires_at", updatable = false)
    private LocalDateTime checkoutExpiresAt;

    @Column(name = "created_at", insertable = false, updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false, nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public Reservation(UserAccount userAccount, String bookingReference, ReservationStatus status, String contactEmail,
                       String contactPhone, BigDecimal totalAmount, String currency, byte[] checkoutTokenHash,
                       LocalDateTime checkoutExpiresAt) {
        this.userAccount = userAccount;
        this.bookingReference = bookingReference != null ? bookingReference.toUpperCase(Locale.ROOT) : null;
        this.status = status != null ? status : ReservationStatus.PENDING;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
        this.totalAmount = totalAmount != null ? totalAmount : BigDecimal.ZERO;
        this.currency = currency != null ? currency.toUpperCase(Locale.ROOT) : null;
        this.checkoutTokenHash = checkoutTokenHash;
        this.checkoutExpiresAt = checkoutExpiresAt;
    }

    public boolean isCheckoutActive(LocalDateTime now) {
        return status == ReservationStatus.PENDING && checkoutExpiresAt != null && checkoutExpiresAt.isAfter(now);
    }
}
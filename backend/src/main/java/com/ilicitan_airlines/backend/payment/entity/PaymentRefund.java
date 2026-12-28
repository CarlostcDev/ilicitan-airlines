package com.ilicitan_airlines.backend.payment.entity;

import com.ilicitan_airlines.backend.payment.enums.RefundStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Table(name = "payment_refund")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PaymentRefund {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", nullable = false, unique = true)
    private Payment payment;

    @NotNull
    @Positive
    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RefundStatus status;

    @Column(name = "provider_reference", unique = true, length = 255)
    private String providerReference;

    @NotNull
    @PositiveOrZero
    @Column(name = "attempts", nullable = false)
    private Integer attempts;

    @Column(name = "next_attempt_at")
    private LocalDateTime nextAttemptAt;

    @Column(name = "created_at", insertable = false, updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false, nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public PaymentRefund(Payment payment, BigDecimal amount, LocalDateTime now) {
        if (amount.signum() <= 0 || amount.compareTo(payment.getAmount()) > 0) throw new IllegalArgumentException("Importe de reembolso inválido");
        this.payment = payment;
        this.amount = amount;
        this.status = RefundStatus.PENDING;
        this.attempts = 0;
        this.nextAttemptAt = now;
    }

    public void retryAt(LocalDateTime next) {
        attempts++;
        nextAttemptAt = next;
    }

    public void updateProvider(String reference, RefundStatus status, LocalDateTime next) {
        if (providerReference != null && !providerReference.equals(reference)) throw new IllegalStateException("El reembolso tiene otra referencia");
        this.providerReference = reference;
        this.status = status;
        this.nextAttemptAt = status == RefundStatus.PENDING ? next : null;
    }
}

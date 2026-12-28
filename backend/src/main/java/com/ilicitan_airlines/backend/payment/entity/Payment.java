package com.ilicitan_airlines.backend.payment.entity;

import com.ilicitan_airlines.backend.payment.enums.PaymentMethod;
import com.ilicitan_airlines.backend.payment.enums.PaymentStatus;
import com.ilicitan_airlines.backend.reservation.entity.Reservation;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Table(name = "payment")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false, unique = true)
    private Reservation reservation;

    @Enumerated(EnumType.STRING)
    @Column(name = "method")
    private PaymentMethod method;

    @NotBlank
    @Size(max = 50)
    @Column(name = "provider", nullable = false, length = 50)
    private String provider;

    @Size(max = 255)
    @Column(name = "transaction_reference", unique = true)
    private String transactionReference;

    @NotNull
    @PositiveOrZero
    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymentStatus status;

    @Column(name = "paid_at_utc")
    private LocalDateTime paidAt;

    @Column(name = "created_at", insertable = false, updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @Builder
    public Payment(Reservation reservation, PaymentMethod method, String provider, String transactionReference,
                   BigDecimal amount, PaymentStatus status, LocalDateTime paidAt) {
        this.reservation = reservation;
        this.method = method;
        this.provider = provider;
        this.transactionReference = transactionReference;
        this.amount = amount;
        this.status = status != null ? status : PaymentStatus.PENDING;
        this.paidAt = paidAt;
    }

    public void markFullyRefunded() {
        if (status != PaymentStatus.COMPLETED) throw new IllegalStateException("El pago no admite reembolso completo");
        status = PaymentStatus.REFUNDED;
    }

    public void startCheckout() {
        if (!canExpireLocally()) {
            throw new IllegalStateException("El proceso de pago ya se ha iniciado");
        }
        this.status = PaymentStatus.PROCESSING;
    }

    public void registerCheckoutSession(String sessionId) {
        if (transactionReference != null) {
            if (!transactionReference.equals(sessionId)) {
                throw new IllegalStateException("El pago ya tiene otra sesión asociada");
            }
            return;
        }

        if (status != PaymentStatus.PROCESSING || paidAt != null) {
            throw new IllegalStateException("El pago no admite una sesión de Stripe");
        }

        this.transactionReference = sessionId;
        this.status = PaymentStatus.PENDING;
    }

    public boolean canExpireLocally() {
        return status == PaymentStatus.PENDING && transactionReference == null && paidAt == null;
    }

    public void cancelPending() {
        if (!canExpireLocally()) {
            throw new IllegalStateException("El pago no se puede cancelar localmente");
        }
        this.status = PaymentStatus.CANCELLED;
    }

    public void cancelUnregisteredCheckout() {
        if (status != PaymentStatus.PROCESSING || transactionReference != null || paidAt != null) {
            throw new IllegalStateException("El proceso de pago no se puede cancelar");
        }
        this.status = PaymentStatus.CANCELLED;
    }

    public void completeCheckout(PaymentMethod method, LocalDateTime paidAt) {
        requireUnfinishedCheckout();

        if (method == null || paidAt == null) {
            throw new IllegalArgumentException("Datos de pago incompletos");
        }

        this.method = method;
        this.paidAt = paidAt;
        this.status = PaymentStatus.COMPLETED;
    }

    public void markCheckoutPending() {
        requireUnfinishedCheckout();
        this.status = PaymentStatus.PENDING;
    }

    public void markCheckoutProcessing() {
        requireUnfinishedCheckout();
        this.status = PaymentStatus.PROCESSING;
    }

    public void closeUnpaidCheckout(PaymentStatus finalStatus) {
        requireUnfinishedCheckout();

        if (finalStatus != PaymentStatus.CANCELLED && finalStatus != PaymentStatus.FAILED) {
            throw new IllegalArgumentException("Estado de finalización inválido");
        }

        this.status = finalStatus;
    }

    private void requireUnfinishedCheckout() {
        if (transactionReference == null || paidAt != null
                || (status != PaymentStatus.PENDING && status != PaymentStatus.PROCESSING)) {
            throw new IllegalStateException("El pago no admite esta operación");
        }
    }
}

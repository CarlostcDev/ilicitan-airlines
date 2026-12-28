package com.ilicitan_airlines.backend.reservation.repository;

import com.ilicitan_airlines.backend.payment.enums.PaymentStatus;
import com.ilicitan_airlines.backend.reservation.entity.Reservation;
import com.ilicitan_airlines.backend.reservation.enums.ReservationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    boolean existsByBookingReference(String bookingReference);

    Optional<Reservation> findByBookingReference(String bookingReference);

    Page<Reservation> findAllByUserAccount_Id(Long userId, Pageable pageable);

    Optional<Reservation> findByCheckoutTokenHash(byte[] checkoutTokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Reservation r WHERE r.id = :id")
    Optional<Reservation> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            SELECT r.id FROM Reservation r
            WHERE r.status = :reservationStatus
            AND r.checkoutExpiresAt <= :now
            AND EXISTS (
                SELECT p.id FROM Payment p
                WHERE p.reservation.id = r.id
                AND p.status = :paymentStatus
                AND p.transactionReference IS NULL
                AND p.paidAt IS NULL
            )
            ORDER BY r.checkoutExpiresAt, r.id
            """)
    List<Long> findExpiredCheckoutIds(
            @Param("now") LocalDateTime now,
            @Param("reservationStatus") ReservationStatus reservationStatus,
            @Param("paymentStatus") PaymentStatus paymentStatus,
            Pageable pageable
    );

    @Query("""
            SELECT r.id FROM Reservation r
            WHERE r.status = :reservationStatus
            AND r.checkoutExpiresAt <= :now
            AND r.id > :afterId
            AND EXISTS (
                SELECT p.id FROM Payment p
                WHERE p.reservation.id = r.id
                AND p.provider = 'STRIPE'
                AND p.paidAt IS NULL
                AND (
                    p.status = :processingStatus
                    OR (p.status = :pendingStatus AND p.transactionReference IS NOT NULL)
                )
            )
            ORDER BY r.id
            """)
    List<Long> findExpiredStripeCheckoutIds(
            @Param("now") LocalDateTime now,
            @Param("reservationStatus") ReservationStatus reservationStatus,
            @Param("processingStatus") PaymentStatus processingStatus,
            @Param("pendingStatus") PaymentStatus pendingStatus,
            @Param("afterId") Long afterId,
            Pageable pageable
    );
}
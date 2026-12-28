package com.ilicitan_airlines.backend.payment.repository;

import com.ilicitan_airlines.backend.payment.entity.PaymentRefund;
import com.ilicitan_airlines.backend.payment.enums.RefundStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PaymentRefundRepository extends JpaRepository<PaymentRefund, Long> {
    Optional<PaymentRefund> findByPayment_Id(Long paymentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM PaymentRefund r WHERE r.id = :id")
    Optional<PaymentRefund> findByIdForUpdate(@Param("id") Long id);

    @Query("SELECT r.id FROM PaymentRefund r WHERE r.status = :status AND r.nextAttemptAt <= :now ORDER BY r.nextAttemptAt, r.id")
    List<Long> findDueIds(@Param("status") RefundStatus status, @Param("now") LocalDateTime now, Pageable pageable);
}

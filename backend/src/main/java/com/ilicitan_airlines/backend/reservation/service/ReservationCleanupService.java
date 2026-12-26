package com.ilicitan_airlines.backend.reservation.service;

import com.ilicitan_airlines.backend.payment.enums.PaymentStatus;
import com.ilicitan_airlines.backend.payment.service.PaymentReconciliationService;
import com.ilicitan_airlines.backend.reservation.enums.ReservationStatus;
import com.ilicitan_airlines.backend.reservation.repository.ReservationRepository;
import com.stripe.exception.StripeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationCleanupService {
    private static final int BATCH_SIZE = 100;

    private final ReservationRepository reservationRepository;
    private final ReservationService reservationService;
    private final PaymentReconciliationService paymentReconciliationService;

    @Scheduled(fixedDelayString = "${reservation.checkout-cleanup-interval-ms}")
    public void cleanup() {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        cleanupLocalCheckouts(now);
        cleanupStripeCheckouts(now);
    }

    private void cleanupLocalCheckouts(LocalDateTime now) {
        List<Long> reservationIds = reservationRepository.findExpiredCheckoutIds(
                now,
                ReservationStatus.PENDING,
                PaymentStatus.PENDING,
                PageRequest.of(0, BATCH_SIZE)
        );

        for (Long reservationId : reservationIds) {
            try {
                reservationService.expireCheckout(reservationId);
            } catch (RuntimeException e) {
                log.error("No se pudo cancelar la reserva caducada {}", reservationId, e);
            }
        }
    }

    private void cleanupStripeCheckouts(LocalDateTime now) {
        Long afterId = 0L;

        while (true) {
            List<Long> reservationIds = reservationRepository.findExpiredStripeCheckoutIds(
                    now,
                    ReservationStatus.PENDING,
                    PaymentStatus.PROCESSING,
                    PaymentStatus.PENDING,
                    afterId,
                    PageRequest.of(0, BATCH_SIZE)
            );

            if (reservationIds.isEmpty()) return;

            for (Long reservationId : reservationIds) {
                try {
                    paymentReconciliationService.expireCheckout(reservationId);
                } catch (StripeException | RuntimeException e) {
                    log.error("No se pudo reconciliar el pago de la reserva {}", reservationId, e);
                }

                afterId = reservationId;
            }

            if (reservationIds.size() < BATCH_SIZE) return;
        }
    }
}
package com.ilicitan_airlines.backend.reservation.service;

import com.ilicitan_airlines.backend.payment.enums.PaymentStatus;
import com.ilicitan_airlines.backend.reservation.enums.ReservationStatus;
import com.ilicitan_airlines.backend.reservation.repository.ReservationRepository;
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
    private final ReservationRepository reservationRepository;
    private final ReservationService reservationService;

    @Scheduled(fixedDelayString = "${reservation.checkout-cleanup-interval-ms}")
    public void cleanup() {
        List<Long> reservationIds = reservationRepository.findExpiredCheckoutIds(
                LocalDateTime.now(ZoneOffset.UTC),
                ReservationStatus.PENDING,
                PaymentStatus.PENDING,
                PageRequest.of(0, 100)
        );

        for (Long reservationId : reservationIds) {
            try {
                reservationService.expireCheckout(reservationId);
            } catch (RuntimeException e) {
                log.error("No se pudo cancelar la reserva caducada {}", reservationId, e);
            }
        }
    }
}
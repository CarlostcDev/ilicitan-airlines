package com.ilicitan_airlines.backend.reservation.service;

import com.ilicitan_airlines.backend.global.service.MailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationMailService {
    private final MailService mailService;

    public record ReservationConfirmedEvent(Long reservationId, String email, String bookingReference) {}

    @Async("mailExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void sendConfirmation(ReservationConfirmedEvent event) {
        try {
            mailService.send(event.email(), "Reserva confirmada - Ilicitan Airlines", """
                    Tu reserva se ha confirmado correctamente.

                    Localizador: %s

                    Puedes consultar y gestionar la reserva utilizando el localizador y el nombre completo de uno de los pasajeros.
                    Conserva esta información de forma privada.
                    """.formatted(event.bookingReference()));
        } catch (RuntimeException e) {
            log.warn("No se pudo enviar el localizador de la reserva {}: {}", event.reservationId(), e.getClass().getSimpleName());
        }
    }
}

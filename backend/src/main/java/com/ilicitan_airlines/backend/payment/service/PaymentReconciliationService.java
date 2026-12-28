package com.ilicitan_airlines.backend.payment.service;

import com.ilicitan_airlines.backend.information.entity.Ticket;
import com.ilicitan_airlines.backend.information.repository.TicketRepository;
import com.ilicitan_airlines.backend.payment.entity.Payment;
import com.ilicitan_airlines.backend.payment.enums.PaymentMethod;
import com.ilicitan_airlines.backend.payment.enums.PaymentStatus;
import com.ilicitan_airlines.backend.payment.repository.PaymentRepository;
import com.ilicitan_airlines.backend.reservation.entity.Reservation;
import com.ilicitan_airlines.backend.reservation.entity.ReservationFlight;
import com.ilicitan_airlines.backend.reservation.enums.ReservationStatus;
import com.ilicitan_airlines.backend.reservation.repository.ReservationFlightRepository;
import com.ilicitan_airlines.backend.reservation.service.ReservationMailService.ReservationConfirmedEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.ilicitan_airlines.backend.reservation.repository.ReservationRepository;
import com.stripe.StripeClient;
import com.stripe.exception.StripeException;
import com.stripe.model.Charge;
import com.stripe.model.PaymentIntent;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionListParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentReconciliationService {
    private static final long RECOVERY_BUFFER_MINUTES = 5;

    private final StripeClient stripeClient;
    private final PaymentRepository paymentRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationFlightRepository reservationFlightRepository;
    private final TicketRepository ticketRepository;
    private final PlatformTransactionManager transactionManager;
    private final ApplicationEventPublisher eventPublisher;

    public void reconcileSession(String sessionId, boolean asynchronousFailure) throws StripeException {
        if (sessionId == null || !sessionId.startsWith("cs_test_")) return;

        Session session = stripeClient.v1().checkout().sessions().retrieve(sessionId);

        if (!Boolean.FALSE.equals(session.getLivemode())) {
            throw new IllegalStateException("La sesión no pertenece al entorno de pruebas");
        }

        if (session.getMetadata() == null || !session.getMetadata().containsKey("checkout_key")) return;

        Long reservationId = Long.valueOf(session.getMetadata().get("reservation_id"));

        ReconciledPayment result = resolveStripeState(session, asynchronousFailure);

        newTransaction().executeWithoutResult(_ -> applySession(reservationId, session, result));
    }

    public void reconcileIntent(String intentId) throws StripeException {
        if (intentId == null || !intentId.startsWith("pi_")) return;

        PaymentIntent initial = stripeClient.v1().paymentIntents().retrieve(intentId);

        if (!Boolean.FALSE.equals(initial.getLivemode())) {
            throw new IllegalStateException("El PaymentIntent no pertenece al entorno de pruebas");
        }

        if (initial.getMetadata() == null || !"native".equals(initial.getMetadata().get("integration"))) return;

        Long reservationId = Long.valueOf(initial.getMetadata().get("reservation_id"));

        try {
            newTransaction().executeWithoutResult(_ -> {
                Reservation reservation = reservationRepository.findByIdForUpdate(reservationId)
                        .orElseThrow(() -> new IllegalStateException("Reserva no encontrada"));
                Payment payment = paymentRepository.findByReservationIdForUpdate(reservationId)
                        .orElseThrow(() -> new IllegalStateException("Pago no encontrado"));

                if (reservation.getCheckoutTokenHash() == null
                        || !"STRIPE".equals(payment.getProvider())
                        || payment.getAmount().compareTo(reservation.getTotalAmount()) != 0
                        || !Objects.equals(intentId, payment.getTransactionReference())) {
                    throw new IllegalStateException("El PaymentIntent no corresponde al pago registrado");
                }

                try {
                    PaymentIntent intent = stripeClient.v1().paymentIntents().retrieve(intentId);
                    PaymentService.validateStripeIntent(
                            intent,
                            reservationId,
                            payment.getId(),
                            payment.getAmount().movePointRight(2).longValueExact(),
                            UUID.nameUUIDFromBytes(reservation.getCheckoutTokenHash()).toString()
                    );

                    if (payment.getStatus() == PaymentStatus.COMPLETED || payment.getStatus() == PaymentStatus.REFUNDED) return;

                    ReconciledPayment result = resolveIntentState(intent);

                    if (payment.getStatus() == PaymentStatus.CANCELLED || payment.getStatus() == PaymentStatus.FAILED) {
                        if (result.status() == PaymentStatus.COMPLETED) {
                            throw new IllegalStateException("Pago completado sobre una reserva cancelada. Revisión manual necesaria");
                        }
                        return;
                    }

                    if (reservation.getStatus() != ReservationStatus.PENDING) {
                        throw new IllegalStateException("La reserva no admite modificaciones");
                    }

                    switch (result.status()) {
                        case COMPLETED -> confirmReservation(reservation, payment, result.method());
                        case CANCELLED -> cancelReservation(reservation, payment, PaymentStatus.CANCELLED);
                        case PROCESSING -> payment.markCheckoutProcessing();
                        case PENDING -> payment.markCheckoutPending();
                        default -> throw new IllegalStateException("Estado de reconciliación inválido");
                    }
                } catch (StripeException e) {
                    throw new StripeReconciliationException(e);
                }
            });
        } catch (StripeReconciliationException e) {
            throw (StripeException) e.getCause();
        }
    }

    private ReconciledPayment resolveIntentState(PaymentIntent intent) throws StripeException {
        return switch (intent.getStatus()) {
            case "succeeded" -> resolvePaidIntent(intent, intent.getAmount());
            case "requires_payment_method", "requires_confirmation" -> new ReconciledPayment(PaymentStatus.PENDING, null);
            case "requires_action", "processing", "requires_capture" -> new ReconciledPayment(PaymentStatus.PROCESSING, null);
            case "canceled" -> {
                if (!Objects.equals(intent.getAmountReceived(), 0L)) {
                    throw new IllegalStateException("El pago cancelado tiene un importe recibido");
                }
                yield new ReconciledPayment(PaymentStatus.CANCELLED, null);
            }
            default -> throw new IllegalStateException("Estado del PaymentIntent no admitido");
        };
    }

    private void expireIntent(ExpiredCheckout checkout) throws StripeException {
        String intentId = checkout.sessionId();
        PaymentIntent intent = stripeClient.v1().paymentIntents().retrieve(intentId);

        PaymentService.validateStripeIntent(
                intent,
                checkout.reservationId(),
                checkout.paymentId(),
                checkout.amount(),
                checkout.checkoutKey()
        );

        if (!"succeeded".equals(intent.getStatus()) && !"canceled".equals(intent.getStatus())) {
            try {
                stripeClient.v1().paymentIntents().cancel(intentId);
            } catch (StripeException e) {
                log.warn("No se pudo cancelar el PaymentIntent del pago {}: {}", checkout.paymentId(), e.getClass().getSimpleName());
            }
        }

        reconcileIntent(intentId);
    }

    public void expireCheckout(Long reservationId) throws StripeException {
        ExpiredCheckout checkout = newTransaction().execute(_ -> findExpiredCheckout(reservationId));

        if (checkout == null) return;

        String sessionId = checkout.sessionId();

        if (sessionId != null && sessionId.startsWith("pi_")) {
            expireIntent(checkout);
            return;
        }

        if (sessionId == null) {
            sessionId = findRemoteSession(checkout);

            if (sessionId == null) {
                if (!LocalDateTime.now(ZoneOffset.UTC).isBefore(checkout.stripeExpiresAt().plusMinutes(RECOVERY_BUFFER_MINUTES))) {
                    newTransaction().executeWithoutResult(_ -> cancelUnregisteredCheckout(checkout));
                }
                return;
            }
        }

        Session session = stripeClient.v1().checkout().sessions().retrieve(sessionId);

        PaymentService.validateStripeSession(
                session,
                checkout.reservationId(),
                checkout.paymentId(),
                checkout.amount(),
                checkout.checkoutKey()
        );

        if ("open".equals(session.getStatus())) {
            try {
                stripeClient.v1().checkout().sessions().expire(sessionId);
            } catch (StripeException e) {
                log.warn("No se pudo expirar la sesión del pago {}: {}", checkout.paymentId(), e.getClass().getSimpleName());
            }
        }

        reconcileSession(sessionId, false);
    }

    private ExpiredCheckout findExpiredCheckout(Long reservationId) {
        Reservation reservation = reservationRepository.findByIdForUpdate(reservationId)
                .orElse(null);

        if (reservation == null || !reservation.isCheckoutExpired(LocalDateTime.now(ZoneOffset.UTC))) return null;

        Payment payment = paymentRepository.findByReservationIdForUpdate(reservationId)
                .orElseThrow(() -> new IllegalStateException("Pago no encontrado"));

        if (payment.getPaidAt() != null
                || !(payment.getStatus() == PaymentStatus.PROCESSING
                || (payment.getStatus() == PaymentStatus.PENDING && payment.getTransactionReference() != null))) {
            return null;
        }

        if (reservation.getCheckoutTokenHash() == null
                || !"STRIPE".equals(payment.getProvider())
                || payment.getAmount().compareTo(reservation.getTotalAmount()) != 0) {
            throw new IllegalStateException("Datos locales del pago inválidos");
        }

        return new ExpiredCheckout(
                reservation.getId(),
                payment.getId(),
                payment.getTransactionReference(),
                UUID.nameUUIDFromBytes(reservation.getCheckoutTokenHash()).toString(),
                payment.getAmount().movePointRight(2).longValueExact(),
                reservation.getCreatedAt(),
                PaymentService.stripeExpiresAt(reservation)
        );
    }

    private String findRemoteSession(ExpiredCheckout checkout) throws StripeException {
        SessionListParams params = SessionListParams.builder()
                .setLimit(100L)
                .setCreated(
                        SessionListParams.Created.builder()
                                .setGte(checkout.createdAt().minusMinutes(RECOVERY_BUFFER_MINUTES).toEpochSecond(ZoneOffset.UTC))
                                .setLte(checkout.stripeExpiresAt().plusMinutes(RECOVERY_BUFFER_MINUTES).toEpochSecond(ZoneOffset.UTC))
                                .build()
                )
                .build();

        String sessionId = null;

        for (Session session : stripeClient.v1().checkout().sessions().list(params).autoPagingIterable()) {
            if (session.getMetadata() == null
                    || !checkout.checkoutKey().equals(session.getMetadata().get("checkout_key"))) {
                continue;
            }

            PaymentService.validateStripeSession(
                    session,
                    checkout.reservationId(),
                    checkout.paymentId(),
                    checkout.amount(),
                    checkout.checkoutKey()
            );

            if (sessionId != null && !sessionId.equals(session.getId())) {
                throw new IllegalStateException("Se han encontrado varias sesiones para el mismo pago");
            }

            sessionId = session.getId();
        }

        return sessionId;
    }

    private void cancelUnregisteredCheckout(ExpiredCheckout checkout) {
        Reservation reservation = reservationRepository.findByIdForUpdate(checkout.reservationId())
                .orElse(null);

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        if (reservation == null
                || !reservation.isCheckoutExpired(now)
                || now.isBefore(PaymentService.stripeExpiresAt(reservation).plusMinutes(RECOVERY_BUFFER_MINUTES))) {
            return;
        }

        Payment payment = paymentRepository.findByReservationIdForUpdate(reservation.getId())
                .orElseThrow(() -> new IllegalStateException("Pago no encontrado"));

        if (!payment.getId().equals(checkout.paymentId())
                || !"STRIPE".equals(payment.getProvider())
                || payment.getStatus() != PaymentStatus.PROCESSING
                || payment.getTransactionReference() != null
                || payment.getPaidAt() != null) {
            return;
        }

        payment.cancelUnregisteredCheckout();
        cancelReservation(reservation);
    }

    private ReconciledPayment resolveStripeState(Session session, boolean asynchronousFailure) throws StripeException {
        PaymentIntent intent = session.getPaymentIntent() != null
                ? stripeClient.v1().paymentIntents().retrieve(session.getPaymentIntent())
                : null;

        if (intent != null && (!Boolean.FALSE.equals(intent.getLivemode())
                || !"eur".equals(intent.getCurrency())
                || !Objects.equals(intent.getAmount(), session.getAmountTotal()))) {
            throw new IllegalStateException("Los datos del PaymentIntent no coinciden con la sesión");
        }

        if ("paid".equals(session.getPaymentStatus())) {
            if (!"complete".equals(session.getStatus())
                    || intent == null
                    || !"succeeded".equals(intent.getStatus())
                    || !Objects.equals(intent.getAmountReceived(), session.getAmountTotal())
                    || intent.getLatestCharge() == null) {
                throw new IllegalStateException("El pago todavía no se puede confirmar");
            }

            return resolvePaidIntent(intent, session.getAmountTotal());
        }

        if (!"unpaid".equals(session.getPaymentStatus())) {
            throw new IllegalStateException("Estado de pago no admitido");
        }

        boolean failedIntent = intent != null
                && Objects.equals(intent.getAmountReceived(), 0L)
                && ("canceled".equals(intent.getStatus()) || "requires_payment_method".equals(intent.getStatus()));

        if ("expired".equals(session.getStatus()) && (intent == null || failedIntent)) {
            return new ReconciledPayment(PaymentStatus.CANCELLED, null);
        }

        if ("complete".equals(session.getStatus()) && intent != null && failedIntent
                && (asynchronousFailure || "canceled".equals(intent.getStatus()) || hasFailedCharge(intent))) {
            return new ReconciledPayment(PaymentStatus.FAILED, null);
        }

        if ("open".equals(session.getStatus())) {
            return new ReconciledPayment(PaymentStatus.PENDING, null);
        }

        return new ReconciledPayment(PaymentStatus.PROCESSING, null);
    }

    private ReconciledPayment resolvePaidIntent(PaymentIntent intent, long amount) throws StripeException {
        if (!"succeeded".equals(intent.getStatus())
                || !Objects.equals(intent.getAmountReceived(), amount)
                || intent.getLatestCharge() == null) {
            throw new IllegalStateException("El pago todavía no se puede confirmar");
        }

        Charge charge = stripeClient.v1().charges().retrieve(intent.getLatestCharge());

        if (!Boolean.FALSE.equals(charge.getLivemode())
                || !Boolean.TRUE.equals(charge.getPaid())
                || !Boolean.TRUE.equals(charge.getCaptured())
                || !"succeeded".equals(charge.getStatus())
                || !"eur".equals(charge.getCurrency())
                || !Objects.equals(charge.getAmountCaptured(), amount)
                || !Objects.equals(charge.getAmountRefunded(), 0L)
                || !Objects.equals(charge.getPaymentIntent(), intent.getId())) {
            throw new IllegalStateException("El cargo no coincide con el pago esperado");
        }

        return new ReconciledPayment(PaymentStatus.COMPLETED, resolvePaymentMethod(charge));
    }

    private boolean hasFailedCharge(PaymentIntent intent) throws StripeException {
        if (intent.getLatestCharge() == null) return false;

        Charge charge = stripeClient.v1().charges().retrieve(intent.getLatestCharge());

        return Boolean.FALSE.equals(charge.getLivemode())
                && Boolean.FALSE.equals(charge.getPaid())
                && "failed".equals(charge.getStatus())
                && "eur".equals(charge.getCurrency())
                && Objects.equals(charge.getAmountCaptured(), 0L)
                && Objects.equals(charge.getPaymentIntent(), intent.getId());
    }

    private PaymentMethod resolvePaymentMethod(Charge charge) {
        var details = charge.getPaymentMethodDetails();

        if (details == null || details.getType() == null) {
            throw new IllegalStateException("Método de pago desconocido");
        }

        return switch (details.getType()) {
            case "card" -> {
                var wallet = details.getCard() != null ? details.getCard().getWallet() : null;
                yield wallet != null && "google_pay".equals(wallet.getType())
                        ? PaymentMethod.GOOGLE_PAY
                        : PaymentMethod.CARD;
            }
            case "paypal" -> PaymentMethod.PAYPAL;
            case "revolut_pay" -> PaymentMethod.REVOLUT_PAY;
            case "bizum" -> PaymentMethod.BIZUM;
            case "pay_by_bank" -> PaymentMethod.PAY_BY_BANK;
            default -> throw new IllegalStateException("Método de pago no admitido");
        };
    }

    private void applySession(Long reservationId, Session session, ReconciledPayment result) {
        Reservation reservation = reservationRepository.findByIdForUpdate(reservationId)
                .orElse(null);

        if (reservation == null) {
            log.warn("Sesión de Stripe asociada a una reserva inexistente");
            return;
        }

        Payment payment = paymentRepository.findByReservationIdForUpdate(reservationId)
                .orElseThrow(() -> new IllegalStateException("Pago no encontrado"));

        if (reservation.getCheckoutTokenHash() == null
                || !"STRIPE".equals(payment.getProvider())
                || payment.getAmount().compareTo(reservation.getTotalAmount()) != 0) {
            throw new IllegalStateException("Datos locales del pago inválidos");
        }

        PaymentService.validateStripeSession(
                session,
                reservation.getId(),
                payment.getId(),
                payment.getAmount().movePointRight(2).longValueExact(),
                UUID.nameUUIDFromBytes(reservation.getCheckoutTokenHash()).toString()
        );

        if (payment.getTransactionReference() != null
                && !payment.getTransactionReference().equals(session.getId())) {
            throw new IllegalStateException("La sesión no corresponde al pago registrado");
        }

        if (payment.getStatus() == PaymentStatus.COMPLETED || payment.getStatus() == PaymentStatus.REFUNDED) return;

        if (payment.getStatus() == PaymentStatus.CANCELLED || payment.getStatus() == PaymentStatus.FAILED) {
            if (result.status() == PaymentStatus.COMPLETED) {
                throw new IllegalStateException("Pago completado sobre una reserva cancelada. Revisión manual necesaria");
            }
            return;
        }

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new IllegalStateException("La reserva no admite modificaciones");
        }

        payment.registerCheckoutSession(session.getId());

        switch (result.status()) {
            case COMPLETED -> confirmReservation(reservation, payment, result.method());
            case CANCELLED, FAILED -> cancelReservation(reservation, payment, result.status());
            case PROCESSING -> payment.markCheckoutProcessing();
            case PENDING -> {}
            default -> throw new IllegalStateException("Estado de reconciliación inválido");
        }
    }

    private void confirmReservation(Reservation reservation, Payment payment, PaymentMethod method) {
        reservationFlightRepository.findAllByReservation_Id(reservation.getId())
                .forEach(ReservationFlight::confirmPending);

        ticketRepository.findAllByReservationFlight_Reservation_Id(reservation.getId())
                .forEach(Ticket::confirmPending);

        payment.completeCheckout(method, LocalDateTime.now(ZoneOffset.UTC));
        reservation.confirmPending();
        eventPublisher.publishEvent(new ReservationConfirmedEvent(reservation.getId(), reservation.getContactEmail(), reservation.getBookingReference()));
    }

    private void cancelReservation(Reservation reservation, Payment payment, PaymentStatus finalStatus) {
        payment.closeUnpaidCheckout(finalStatus);
        cancelReservation(reservation);
    }

    private void cancelReservation(Reservation reservation) {
        reservationFlightRepository.findAllByReservation_Id(reservation.getId())
                .forEach(ReservationFlight::cancelPending);

        ticketRepository.findAllByReservationFlight_Reservation_Id(reservation.getId())
                .forEach(Ticket::cancelPending);

        reservation.cancelPending();
    }

    private TransactionTemplate newTransaction() {
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);
        transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transaction.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
        return transaction;
    }

    private static class StripeReconciliationException extends RuntimeException {
        private StripeReconciliationException(StripeException cause) {
            super(cause);
        }
    }

    private record ReconciledPayment(PaymentStatus status, PaymentMethod method) {}

    private record ExpiredCheckout(
            Long reservationId,
            Long paymentId,
            String sessionId,
            String checkoutKey,
            long amount,
            LocalDateTime createdAt,
            LocalDateTime stripeExpiresAt
    ) {}
}

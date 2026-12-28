package com.ilicitan_airlines.backend.payment.service;

import com.ilicitan_airlines.backend.payment.entity.Payment;
import com.ilicitan_airlines.backend.payment.entity.PaymentRefund;
import com.ilicitan_airlines.backend.payment.enums.PaymentStatus;
import com.ilicitan_airlines.backend.payment.enums.RefundStatus;
import com.ilicitan_airlines.backend.payment.repository.PaymentRefundRepository;
import com.ilicitan_airlines.backend.payment.repository.PaymentRepository;
import com.stripe.StripeClient;
import com.stripe.exception.StripeException;
import com.stripe.model.Refund;
import com.stripe.net.RequestOptions;
import com.stripe.param.RefundCreateParams;
import com.stripe.param.RefundListParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentRefundService {
    private final PaymentRefundRepository refundRepository;
    private final PaymentRepository paymentRepository;
    private final StripeClient stripeClient;
    private final PlatformTransactionManager transactionManager;

    @Scheduled(fixedDelayString = "${payment.refund.reconciliation-interval-ms:30000}")
    public void reconcileRefunds() {
        var ids = refundRepository.findDueIds(RefundStatus.PENDING, LocalDateTime.now(ZoneOffset.UTC), PageRequest.of(0, 25));
        var transaction = new TransactionTemplate(transactionManager);
        transaction.setTimeout(60);
        for (Long id : ids) {
            try {
                transaction.executeWithoutResult(_ -> process(id));
            } catch (RuntimeException e) {
                log.error("No se pudo procesar el reembolso {}: {}", id, e.getClass().getSimpleName());
            }
        }
    }

    private void process(Long id) {
        PaymentRefund refund = refundRepository.findByIdForUpdate(id).orElse(null);
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        if (refund == null || refund.getStatus() != RefundStatus.PENDING || refund.getNextAttemptAt() == null || refund.getNextAttemptAt().isAfter(now)) return;
        Payment payment = paymentRepository.findByReservationIdForUpdate(refund.getPayment().getReservation().getId()).orElseThrow();
        String reference = payment.getTransactionReference();
        if (!"STRIPE".equals(payment.getProvider()) || payment.getStatus() != PaymentStatus.COMPLETED || reference == null) {
            refund.updateProvider(refund.getProviderReference(), RefundStatus.FAILED, null);
            return;
        }
        if (reference.startsWith("demo_")) {
            refund.updateProvider("demo_refund_" + refund.getId(), RefundStatus.SIMULATED, null);
            markFullRefund(payment, refund);
            return;
        }
        LocalDateTime next = now.plusMinutes(5);
        refund.retryAt(next);
        try {
            String intentId = validatePaymentIntent(payment);
            long amount = refund.getAmount().movePointRight(2).longValueExact();
            String key = "ilicitan-refund-" + intentId + "-" + refund.getId();
            RequestOptions options = RequestOptions.builder().setIdempotencyKey(key).setConnectTimeout(5000).setReadTimeout(15000).setMaxNetworkRetries(1).build();
            Refund providerRefund = refund.getProviderReference() == null ? findExisting(intentId, key) : stripeClient.v1().refunds().retrieve(refund.getProviderReference());
            if (providerRefund == null) {
                providerRefund = stripeClient.v1().refunds().create(RefundCreateParams.builder().setPaymentIntent(intentId)
                        .setAmount(amount).putMetadata("refund_key", key).build(), options);
            }
            if (!Objects.equals(providerRefund.getPaymentIntent(), intentId) || !Objects.equals(providerRefund.getAmount(), amount)
                    || !"eur".equals(providerRefund.getCurrency()) || providerRefund.getMetadata() == null || !key.equals(providerRefund.getMetadata().get("refund_key"))) {
                throw new IllegalStateException("El proveedor devolvió un reembolso distinto al solicitado");
            }
            RefundStatus status = switch (providerRefund.getStatus()) {
                case "succeeded" -> RefundStatus.SUCCEEDED;
                case "failed", "canceled" -> RefundStatus.FAILED;
                default -> RefundStatus.PENDING;
            };
            refund.updateProvider(providerRefund.getId(), status, next);
            if (status == RefundStatus.SUCCEEDED) markFullRefund(payment, refund);
        } catch (StripeException e) {
            Integer code = e.getStatusCode();
            if (code != null && code >= 400 && code < 500 && code != 409 && code != 429) {
                refund.updateProvider(refund.getProviderReference(), RefundStatus.FAILED, null);
            }
            log.warn("Stripe no pudo procesar el reembolso {}: {}", refund.getId(), e.getClass().getSimpleName());
        } catch (IllegalStateException | IllegalArgumentException | ResponseStatusException e) {
            refund.updateProvider(refund.getProviderReference(), RefundStatus.FAILED, null);
            log.warn("Reembolso {} requiere revisión", refund.getId());
        }
    }

    private String validatePaymentIntent(Payment payment) throws StripeException {
        String reference = payment.getTransactionReference();
        var reservation = payment.getReservation();
        if (reservation.getCheckoutTokenHash() == null) throw new IllegalStateException("Pago sin proceso de compra verificable");
        String checkoutKey = UUID.nameUUIDFromBytes(reservation.getCheckoutTokenHash()).toString();
        long amount = payment.getAmount().movePointRight(2).longValueExact();
        String intentId;
        if (reference.startsWith("pi_")) intentId = reference;
        else if (reference.startsWith("cs_test_")) {
            var session = stripeClient.v1().checkout().sessions().retrieve(reference);
            PaymentService.validateStripeSession(session, reservation.getId(), payment.getId(), amount, checkoutKey);
            intentId = session.getPaymentIntent();
        } else throw new IllegalStateException("Referencia de pago no admitida");
        var intent = stripeClient.v1().paymentIntents().retrieve(intentId);
        if (reference.startsWith("pi_")) PaymentService.validateStripeIntent(intent, reservation.getId(), payment.getId(), amount, checkoutKey);
        if (!Boolean.FALSE.equals(intent.getLivemode()) || !"succeeded".equals(intent.getStatus()) || !"eur".equals(intent.getCurrency())
                || !Objects.equals(intent.getAmountReceived(), amount)) throw new IllegalStateException("Pago no verificado en Stripe Test");
        return intentId;
    }

    private Refund findExisting(String intentId, String key) throws StripeException {
        String cursor = null;
        do {
            var builder = RefundListParams.builder().setPaymentIntent(intentId).setLimit(100L);
            if (cursor != null) builder.setStartingAfter(cursor);
            var page = stripeClient.v1().refunds().list(builder.build());
            for (Refund refund : page.getData()) {
                if (refund.getMetadata() != null && key.equals(refund.getMetadata().get("refund_key"))) return refund;
            }
            if (!Boolean.TRUE.equals(page.getHasMore()) || page.getData().isEmpty()) return null;
            cursor = page.getData().getLast().getId();
        } while (true);
    }

    private static void markFullRefund(Payment payment, PaymentRefund refund) {
        if (refund.getAmount().compareTo(payment.getAmount()) == 0) payment.markFullyRefunded();
    }
}

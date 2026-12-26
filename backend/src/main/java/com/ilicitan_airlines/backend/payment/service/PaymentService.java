package com.ilicitan_airlines.backend.payment.service;

import com.ilicitan_airlines.backend.identify.service.TokenService;
import com.ilicitan_airlines.backend.payment.dto.user.request.CreatePaymentCheckoutRequest;
import com.ilicitan_airlines.backend.payment.dto.user.response.PaymentCheckoutResponse;
import com.ilicitan_airlines.backend.payment.dto.user.response.PaymentStatusResponse;
import com.ilicitan_airlines.backend.payment.entity.Payment;
import com.ilicitan_airlines.backend.payment.enums.PaymentStatus;
import com.ilicitan_airlines.backend.payment.repository.PaymentRepository;
import com.ilicitan_airlines.backend.reservation.entity.Reservation;
import com.ilicitan_airlines.backend.reservation.repository.ReservationRepository;
import com.stripe.StripeClient;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.checkout.Session;
import com.stripe.net.RequestOptions;
import com.stripe.param.PaymentIntentCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {
    private static final long STRIPE_EXPIRATION_BUFFER_MINUTES = 35;
    private static final Set<String> PAYMENT_METHOD_TYPES = Set.of("card", "paypal", "revolut_pay", "bizum", "pay_by_bank");

    private final PaymentRepository paymentRepository;
    private final ReservationRepository reservationRepository;
    private final TokenService tokenService;
    private final StripeClient stripeClient;

    @Transactional(timeout = 60)
    public PaymentCheckoutResponse createCheckout(Long userId, CreatePaymentCheckoutRequest request) {
        Reservation reservation = requireReservation(userId, request);
        Payment payment = requirePayment(reservation.getId());

        if (!reservation.isCheckoutActive(LocalDateTime.now(ZoneOffset.UTC))
                || payment.getPaidAt() != null
                || (payment.getStatus() != PaymentStatus.PENDING && payment.getStatus() != PaymentStatus.PROCESSING)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El pago ya no está disponible");
        }

        if (!"STRIPE".equals(payment.getProvider()) || payment.getAmount().compareTo(reservation.getTotalAmount()) != 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Los datos del pago no son válidos");
        }

        long amount = payment.getAmount().movePointRight(2).longValueExact();
        if (amount < 50 || amount > 99_999_999L) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Importe no admitido por el proveedor de pago");
        }

        String checkoutKey = UUID.nameUUIDFromBytes(reservation.getCheckoutTokenHash()).toString();
        String reference = payment.getTransactionReference();
        PaymentIntent intent;

        try {
            if (reference == null && payment.canExpireLocally()) {
                PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                        .setAmount(amount)
                        .setCurrency("eur")
                        .setCaptureMethod(PaymentIntentCreateParams.CaptureMethod.AUTOMATIC)
                        .setDescription("Reserva Ilicitan Airlines")
                        .setAutomaticPaymentMethods(PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                .setEnabled(true)
                                .build())
                        .putMetadata("reservation_id", reservation.getId().toString())
                        .putMetadata("payment_id", payment.getId().toString())
                        .putMetadata("checkout_key", checkoutKey)
                        .putMetadata("integration", "native")
                        .build();

                RequestOptions options = RequestOptions.builder()
                        .setIdempotencyKey("ilicitan-intent-" + checkoutKey)
                        .setConnectTimeout(5000)
                        .setReadTimeout(15000)
                        .setMaxNetworkRetries(1)
                        .build();

                intent = stripeClient.v1().paymentIntents().create(params, options);
                validateStripeIntent(intent, reservation.getId(), payment.getId(), amount, checkoutKey);
                payment.startCheckout();
                payment.registerCheckoutSession(intent.getId());
            } else if (reference != null && reference.startsWith("pi_")) {
                intent = stripeClient.v1().paymentIntents().retrieve(reference);
                validateStripeIntent(intent, reservation.getId(), payment.getId(), amount, checkoutKey);
                if (!reference.equals(intent.getId())) {
                    throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "El pago de Stripe no corresponde a la reserva");
                }
            } else {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Existe un proceso de pago anterior pendiente");
            }
        } catch (StripeException e) {
            log.warn("Error de Stripe en el pago {}: {}", payment.getId(), e.getClass().getSimpleName());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo preparar el pago");
        }

        if (!reservation.isCheckoutActive(LocalDateTime.now(ZoneOffset.UTC))
                || !Set.of("requires_payment_method", "requires_confirmation").contains(intent.getStatus())
                || intent.getClientSecret() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El pago ya no admite otra confirmación");
        }

        payment.markCheckoutPending();

        return new PaymentCheckoutResponse(
                payment.getId(),
                intent.getClientSecret(),
                reservation.getCheckoutExpiresAt()
        );
    }

    @Transactional(readOnly = true)
    public PaymentStatusResponse getPaymentStatus(Long userId, Long reservationId, String checkoutToken) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));

        validateReservationAccess(reservation, userId, checkoutToken);

        Payment payment = paymentRepository.findByReservation_Id(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pago no encontrado"));

        return new PaymentStatusResponse(
                payment.getId(),
                reservation.getId(),
                reservation.getBookingReference(),
                reservation.getStatus(),
                payment.getStatus(),
                payment.getMethod(),
                payment.getAmount(),
                reservation.getCheckoutExpiresAt(),
                payment.getPaidAt()
        );
    }

    static void validateStripeIntent(PaymentIntent intent, Long reservationId, Long paymentId, long amount, String checkoutKey) {
        if (!Boolean.FALSE.equals(intent.getLivemode())
                || intent.getId() == null
                || !intent.getId().startsWith("pi_")
                || !"eur".equals(intent.getCurrency())
                || !"automatic".equals(intent.getCaptureMethod())
                || !Objects.equals(intent.getAmount(), amount)
                || intent.getPaymentMethodTypes() == null
                || intent.getPaymentMethodTypes().isEmpty()
                || !PAYMENT_METHOD_TYPES.containsAll(intent.getPaymentMethodTypes())
                || intent.getMetadata() == null
                || !"native".equals(intent.getMetadata().get("integration"))
                || !reservationId.toString().equals(intent.getMetadata().get("reservation_id"))
                || !paymentId.toString().equals(intent.getMetadata().get("payment_id"))
                || !checkoutKey.equals(intent.getMetadata().get("checkout_key"))) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "El PaymentIntent no corresponde al pago solicitado");
        }
    }

    static LocalDateTime stripeExpiresAt(Reservation reservation) {
        return reservation.getCheckoutExpiresAt().plusMinutes(STRIPE_EXPIRATION_BUFFER_MINUTES);
    }

    static void validateStripeSession(Session session, Long reservationId, Long paymentId, long amount, String checkoutKey) {
        if (!Boolean.FALSE.equals(session.getLivemode())
                || session.getId() == null
                || !session.getId().startsWith("cs_test_")
                || !"payment".equals(session.getMode())
                || !"eur".equals(session.getCurrency())
                || !Objects.equals(session.getAmountTotal(), amount)
                || !Objects.equals(session.getClientReferenceId(), paymentId.toString())
                || session.getMetadata() == null
                || !reservationId.toString().equals(session.getMetadata().get("reservation_id"))
                || !paymentId.toString().equals(session.getMetadata().get("payment_id"))
                || !checkoutKey.equals(session.getMetadata().get("checkout_key"))) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "La sesión de Stripe no corresponde al pago solicitado");
        }
    }

    private Reservation requireReservation(Long userId, CreatePaymentCheckoutRequest request) {
        Reservation reservation = reservationRepository.findByIdForUpdate(request.reservationId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));

        validateReservationAccess(reservation, userId, request.checkoutToken());

        return reservation;
    }

    private void validateReservationAccess(Reservation reservation, Long userId, String checkoutToken) {
        Long ownerId = reservation.getUserAccount() != null ? reservation.getUserAccount().getId() : null;

        if (!Objects.equals(ownerId, userId)
                || reservation.getCheckoutTokenHash() == null
                || !MessageDigest.isEqual(reservation.getCheckoutTokenHash(), tokenService.hashOpaqueToken(checkoutToken))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada");
        }
    }

    private Payment requirePayment(Long reservationId) {
        return paymentRepository.findByReservationIdForUpdate(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pago no encontrado"));
    }

}

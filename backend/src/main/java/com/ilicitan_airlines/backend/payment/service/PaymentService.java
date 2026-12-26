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
import com.stripe.model.checkout.Session;
import com.stripe.net.RequestOptions;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {
    private static final long STRIPE_EXPIRATION_BUFFER_MINUTES = 35;

    private final PaymentRepository paymentRepository;
    private final ReservationRepository reservationRepository;
    private final TokenService tokenService;
    private final StripeClient stripeClient;
    private final PlatformTransactionManager transactionManager;

    @Value("${payment.stripe.success-url}")
    private String successUrl;

    @Value("${payment.stripe.cancel-url}")
    private String cancelUrl;

    public PaymentCheckoutResponse createCheckout(Long userId, CreatePaymentCheckoutRequest request) {
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);
        transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transaction.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);

        CheckoutContext checkout = Objects.requireNonNull(
                transaction.execute(_ -> prepareCheckout(userId, request))
        );

        Session session;

        try {
            if (checkout.transactionReference() == null) {
                Session createdSession = createStripeSession(checkout);
                validateStripeSession(createdSession, checkout);

                transaction.executeWithoutResult(_ -> registerSession(checkout, createdSession.getId()));

                session = stripeClient.v1().checkout().sessions().retrieve(createdSession.getId());
            } else {
                session = stripeClient.v1().checkout().sessions().retrieve(checkout.transactionReference());
            }
        } catch (StripeException e) {
            log.warn("Error de Stripe en el pago {}: {}", checkout.paymentId(), e.getClass().getSimpleName());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo acceder al proceso de pago");
        }

        validateStripeSession(session, checkout);

        if (!"open".equals(session.getStatus()) || session.getUrl() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La sesión de pago ya no está disponible");
        }

        return Objects.requireNonNull(transaction.execute(_ -> {
            Reservation reservation = requireReservation(userId, request);
            Payment payment = requirePayment(reservation.getId());

            if (!reservation.isCheckoutActive(LocalDateTime.now(ZoneOffset.UTC))
                    || payment.getStatus() != PaymentStatus.PENDING
                    || !Objects.equals(payment.getTransactionReference(), session.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El proceso de pago ya no está disponible");
            }

            return new PaymentCheckoutResponse(
                    payment.getId(),
                    session.getUrl(),
                    reservation.getCheckoutExpiresAt()
            );
        }));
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

    private CheckoutContext prepareCheckout(Long userId, CreatePaymentCheckoutRequest request) {
        Reservation reservation = requireReservation(userId, request);

        if (!reservation.isCheckoutActive(LocalDateTime.now(ZoneOffset.UTC))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La reserva ya no está disponible para el pago");
        }

        Payment payment = requirePayment(reservation.getId());

        if (!"STRIPE".equals(payment.getProvider()) || payment.getAmount().compareTo(reservation.getTotalAmount()) != 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Los datos del pago no son válidos");
        }

        long amount = payment.getAmount().movePointRight(2).longValueExact();

        if (amount < 50 || amount > 99_999_999L) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Importe no admitido por el proveedor de pago");
        }

        if (payment.canExpireLocally()) {
            payment.startCheckout();
        } else if (payment.getPaidAt() != null
                || !((payment.getStatus() == PaymentStatus.PROCESSING && payment.getTransactionReference() == null)
                || (payment.getStatus() == PaymentStatus.PENDING && payment.getTransactionReference() != null))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El pago ya no está disponible");
        }

        if (payment.getTransactionReference() != null && !payment.getTransactionReference().startsWith("cs_test_")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La sesión no pertenece al entorno de pruebas");
        }

        return new CheckoutContext(
                reservation.getId(),
                payment.getId(),
                amount,
                reservation.getContactEmail(),
                stripeExpiresAt(reservation).toEpochSecond(ZoneOffset.UTC),
                UUID.nameUUIDFromBytes(reservation.getCheckoutTokenHash()).toString(),
                payment.getTransactionReference()
        );
    }

    private Session createStripeSession(CheckoutContext checkout) throws StripeException {
        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(successUrl)
                .setCancelUrl(cancelUrl)
                .setCustomerEmail(checkout.email())
                .setClientReferenceId(checkout.paymentId().toString())
                .setExpiresAt(checkout.stripeExpiresAt())
                .putMetadata("reservation_id", checkout.reservationId().toString())
                .putMetadata("payment_id", checkout.paymentId().toString())
                .putMetadata("checkout_key", checkout.checkoutKey())
                .setAdaptivePricing(
                        SessionCreateParams.AdaptivePricing.builder()
                                .setEnabled(false)
                                .build()
                )
                .addAllowedPaymentMethodType(SessionCreateParams.AllowedPaymentMethodType.CARD)
                .addAllowedPaymentMethodType(SessionCreateParams.AllowedPaymentMethodType.PAYPAL)
                .addAllowedPaymentMethodType(SessionCreateParams.AllowedPaymentMethodType.REVOLUT_PAY)
                .addAllowedPaymentMethodType(SessionCreateParams.AllowedPaymentMethodType.BIZUM)
                .addAllowedPaymentMethodType(SessionCreateParams.AllowedPaymentMethodType.PAY_BY_BANK)
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setQuantity(1L)
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency("eur")
                                                .setUnitAmount(checkout.amount())
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName("Reserva Ilicitan Airlines")
                                                                .build()
                                                )
                                                .build()
                                )
                                .build()
                )
                .build();

        RequestOptions options = RequestOptions.builder()
                .setIdempotencyKey("ilicitan-checkout-" + checkout.checkoutKey())
                .setConnectTimeout(5000)
                .setReadTimeout(15000)
                .setMaxNetworkRetries(1)
                .build();

        return stripeClient.v1().checkout().sessions().create(params, options);
    }

    private void registerSession(CheckoutContext checkout, String sessionId) {
        reservationRepository.findByIdForUpdate(checkout.reservationId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));

        Payment payment = requirePayment(checkout.reservationId());

        if (!payment.getId().equals(checkout.paymentId())) {
            throw new IllegalStateException("El pago asociado a la reserva ha cambiado");
        }

        payment.registerCheckoutSession(sessionId);
    }

    static LocalDateTime stripeExpiresAt(Reservation reservation) {
        return reservation.getCheckoutExpiresAt().plusMinutes(STRIPE_EXPIRATION_BUFFER_MINUTES);
    }

    private void validateStripeSession(Session session, CheckoutContext checkout) {
        validateStripeSession(session, checkout.reservationId(), checkout.paymentId(), checkout.amount(), checkout.checkoutKey());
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

    private record CheckoutContext(
            Long reservationId,
            Long paymentId,
            long amount,
            String email,
            long stripeExpiresAt,
            String checkoutKey,
            String transactionReference
    ) {}
}
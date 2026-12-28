package com.ilicitan_airlines.backend.payment.controller.user;

import com.ilicitan_airlines.backend.global.enums.RateLimitScope;
import com.ilicitan_airlines.backend.global.service.RateLimitService;
import com.ilicitan_airlines.backend.payment.dto.user.request.CreatePaymentCheckoutRequest;
import com.ilicitan_airlines.backend.payment.dto.user.response.PaymentCheckoutResponse;
import com.ilicitan_airlines.backend.payment.dto.user.response.PaymentStatusResponse;
import com.ilicitan_airlines.backend.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

@RestController
@RequiredArgsConstructor
@RequestMapping("/payments")
@Tag(name = "Payments", description = "User payments for bookings")
public class PaymentController {
    private final PaymentService paymentService;
    private final RateLimitService rateLimitService;

    @Value("${payment.checkout.max-requests-per-ip}")
    private int checkoutMaxRequestsPerIp;

    @Value("${payment.checkout.max-requests-per-token}")
    private int checkoutMaxRequestsPerToken;

    @Value("${payment.checkout.window-minutes}")
    private long checkoutWindowMinutes;

    @Value("${payment.status.max-requests-per-ip}")
    private int statusMaxRequestsPerIp;

    @Value("${payment.status.max-requests-per-token}")
    private int statusMaxRequestsPerToken;

    @Value("${payment.status.window-minutes}")
    private long statusWindowMinutes;

    @PostMapping("/checkout")
    @Operation(summary = "Crear o recuperar un PaymentIntent")
    public ResponseEntity<PaymentCheckoutResponse> createCheckout(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreatePaymentCheckoutRequest request,
            @Parameter(hidden = true) @RequestHeader("CF-Connecting-IP") String ip
    ) {
        Long userId = getUserId(jwt);

        enforceRateLimit(
                ip,
                request.checkoutToken(),
                RateLimitScope.PAYMENT_CHECKOUT_IP,
                RateLimitScope.PAYMENT_CHECKOUT_TOKEN,
                checkoutMaxRequestsPerIp,
                checkoutMaxRequestsPerToken,
                Duration.ofMinutes(checkoutWindowMinutes)
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(paymentService.createCheckout(userId, request));
    }

    @GetMapping("/{reservationId}/status")
    @Operation(summary = "Consultar el estado del pago de una reserva")
    public ResponseEntity<PaymentStatusResponse> getPaymentStatus(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable @Positive Long reservationId,
            @RequestHeader("X-Checkout-Token") @Pattern(regexp = "^[A-Za-z0-9_-]{43}$") String checkoutToken,
            @Parameter(hidden = true) @RequestHeader("CF-Connecting-IP") String ip
    ) {
        Long userId = getUserId(jwt);

        enforceRateLimit(
                ip,
                checkoutToken,
                RateLimitScope.PAYMENT_STATUS_IP,
                RateLimitScope.PAYMENT_STATUS_TOKEN,
                statusMaxRequestsPerIp,
                statusMaxRequestsPerToken,
                Duration.ofMinutes(statusWindowMinutes)
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(paymentService.getPaymentStatus(userId, reservationId, checkoutToken));
    }

    @Hidden
    @GetMapping(value = "/return", produces = MediaType.TEXT_PLAIN_VALUE)
    @Operation(summary = "Retorno del cliente tras finalizar el proceso de pago")
    public ResponseEntity<String> returnFromCheckout() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .contentType(new MediaType(MediaType.TEXT_PLAIN, StandardCharsets.UTF_8))
                .body("El proceso de pago ha finalizado. Vuelve a Ilicitan Airlines para consultar el estado de tu reserva.");
    }

    private void enforceRateLimit(String ip, String checkoutToken, RateLimitScope ipScope,
                                  RateLimitScope tokenScope, int ipLimit, int tokenLimit, Duration window) {
        if (ip.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dirección IP inválida");
        }

        if (!rateLimitService.tryAcquire(ipScope, ip.trim(), ipLimit, window)
                || !rateLimitService.tryAcquire(tokenScope, checkoutToken, tokenLimit, window)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
        }
    }

    private Long getUserId(Jwt jwt) {
        if (jwt == null) return null;

        String subject = jwt.getSubject();

        if (subject == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        try {
            return Long.valueOf(subject);
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }
}

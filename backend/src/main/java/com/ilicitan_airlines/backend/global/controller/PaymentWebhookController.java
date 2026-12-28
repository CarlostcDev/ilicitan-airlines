package com.ilicitan_airlines.backend.global.controller;

import io.swagger.v3.oas.annotations.Operation;

import com.ilicitan_airlines.backend.payment.service.PaymentReconciliationService;
import com.nimbusds.jose.shaded.gson.JsonParser;
import com.nimbusds.jose.shaded.gson.JsonSyntaxException;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.net.Webhook;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

@Slf4j
@Hidden
@RestController
@RequiredArgsConstructor
@RequestMapping("/payments/stripe")
public class PaymentWebhookController {
    private final PaymentReconciliationService paymentReconciliationService;

    @Value("${payment.stripe.webhook-secret}")
    private String webhookSecret;

    @PostMapping(value = "/webhook", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Recibir un evento firmado de Stripe Test")
    public ResponseEntity<Void> receiveWebhook(
            @RequestBody byte[] payload,
            @RequestHeader("Stripe-Signature") String signature
    ) {
        Event event;

        try {
            event = Webhook.constructEvent(
                    new String(payload, StandardCharsets.UTF_8),
                    signature,
                    webhookSecret
            );
        } catch (SignatureVerificationException | JsonSyntaxException e) {
            return ResponseEntity.badRequest().build();
        }

        if (!Boolean.FALSE.equals(event.getLivemode())) {
            return ResponseEntity.badRequest().build();
        }

        switch (event.getType()) {
            case "payment_intent.succeeded",
                 "payment_intent.processing",
                 "payment_intent.payment_failed",
                 "payment_intent.requires_action",
                 "payment_intent.canceled" -> {
                var data = JsonParser.parseString(event.getDataObjectDeserializer().getRawJson()).getAsJsonObject();

                if (!data.has("id")) return ResponseEntity.badRequest().build();

                try {
                    paymentReconciliationService.reconcileIntent(data.get("id").getAsString());
                } catch (StripeException e) {
                    log.warn("No se pudo reconciliar el evento {}: {}", event.getId(), e.getClass().getSimpleName());
                    return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
                }
            }
            case "checkout.session.completed",
                 "checkout.session.async_payment_succeeded",
                 "checkout.session.async_payment_failed",
                 "checkout.session.expired" -> {
                var data = JsonParser.parseString(event.getDataObjectDeserializer().getRawJson()).getAsJsonObject();

                if (!data.has("id")) return ResponseEntity.badRequest().build();

                try {
                    paymentReconciliationService.reconcileSession(
                            data.get("id").getAsString(),
                            "checkout.session.async_payment_failed".equals(event.getType())
                    );
                } catch (StripeException e) {
                    log.warn("No se pudo reconciliar el evento {}: {}", event.getId(), e.getClass().getSimpleName());
                    return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
                }
            }
        }

        return ResponseEntity.ok().build();
    }
}

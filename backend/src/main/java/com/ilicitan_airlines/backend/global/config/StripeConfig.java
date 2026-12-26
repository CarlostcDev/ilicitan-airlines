package com.ilicitan_airlines.backend.global.config;

import com.stripe.StripeClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StripeConfig {
    @Bean
    public StripeClient stripeClient(@Value("${payment.stripe.secret-key}") String secretKey) {
        if (!secretKey.startsWith("sk_test_") || secretKey.equals("sk_test_")) {
            throw new IllegalStateException("Stripe requiere una clave secreta de pruebas");
        }

        return new StripeClient(secretKey);
    }
}
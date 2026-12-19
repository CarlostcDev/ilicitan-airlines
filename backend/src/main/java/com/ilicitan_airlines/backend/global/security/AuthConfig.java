package com.ilicitan_airlines.backend.global.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import java.io.IOException;
import java.security.interfaces.RSAPublicKey;

@Configuration
public class AuthConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new Argon2PasswordEncoder(16, 32, 1, 19456, 2);
    }

    @Bean
    RSAPublicKey jwtPublicKey(@Value("${auth.jwt.public-key}") Resource publicKey) throws IOException {
        try (var input = publicKey.getInputStream()) {
            return RsaKeyConverters.x509().convert(input);
        }
    }

    @Bean
    JwtEncoder jwtEncoder(RSAPublicKey publicKey, @Value("${auth.jwt.private-key}") Resource privateKey) throws IOException {
        try (var input = privateKey.getInputStream()) {
            return NimbusJwtEncoder.withKeyPair(publicKey, RsaKeyConverters.pkcs8().convert(input)).build();
        }
    }

    @Bean
    JwtDecoder jwtDecoder(
            RSAPublicKey publicKey,
            SessionJwtValidator sessionJwtValidator,
            @Value("${auth.jwt.issuer}") String issuer,
            @Value("${auth.jwt.audience}") String audience
    ) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(publicKey)
                .signatureAlgorithm(SignatureAlgorithm.RS256)
                .build();

        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(issuer),
                new JwtAudienceValidator(audience),
                sessionJwtValidator
        ));

        return decoder;
    }
}
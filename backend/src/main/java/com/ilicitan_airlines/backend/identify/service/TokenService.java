package com.ilicitan_airlines.backend.identify.service;

import com.ilicitan_airlines.backend.identify.entity.UserAccount;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TokenService {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private final JwtEncoder jwtEncoder;

    @Value("${auth.jwt.issuer}")
    private String issuer;

    @Value("${auth.jwt.audience}")
    private String audience;

    @Getter
    @Value("${auth.jwt.access-token-expiration-seconds}")
    private long accessTokenExpiresIn;

    @Value("${auth.email-verification.hmac-key}")
    private String emailVerificationHmacKey;

    private SecretKeySpec emailVerificationKey;

    @PostConstruct
    void init() {
        byte[] key = Base64.getDecoder().decode(emailVerificationHmacKey);
        if (key.length < 32) throw new IllegalStateException("Clave HMAC inválida");
        emailVerificationKey = new SecretKeySpec(key, "HmacSHA256");
    }

    public String generateAccessToken(UserAccount userAccount, UUID familyId) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .audience(List.of(audience))
                .subject(userAccount.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(accessTokenExpiresIn))
                .id(UUID.randomUUID().toString())
                .claim("role", userAccount.getRole().getCode())
                .claim("sid", familyId.toString())
                .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(SignatureAlgorithm.RS256).build(), claims)).getTokenValue();
    }

    public String generateOpaqueToken() {
        byte[] token = new byte[32];
        SECURE_RANDOM.nextBytes(token);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(token);
    }

    public byte[] hashOpaqueToken(String refreshToken) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(refreshToken.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("No se pudo calcular el hash del refresh token", e);
        }
    }

    public String generateVerificationCode() {
        return String.format(Locale.ROOT, "%06d", SECURE_RANDOM.nextInt(1_000_000));
    }

    public byte[] hashEmailVerificationCode(String email, String code) {
        return hashVerificationCode(email + ":" + code);
    }

    public byte[] hashPasswordResetCode(Long userId, String code) {
        return hashVerificationCode("password-reset:" + userId + ":" + code);
    }

    private byte[] hashVerificationCode(String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(emailVerificationKey);
            return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo proteger el código de verificación", e);
        }
    }
}
package com.ilicitan_airlines.backend.identify.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class PassengerDocumentCryptoService {
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final byte VERSION = 1;
    private static final byte RESERVATION_CONTEXT = 2;
    private static final byte API_CONTEXT = 3;
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 128;

    private final SecretKey secretKey;
    private final SecureRandom secureRandom = new SecureRandom();

    public PassengerDocumentCryptoService(
            @Value("${passenger.document.encryption-key}") String encryptionKey
    ) {
        byte[] key = Base64.getDecoder().decode(encryptionKey);
        if (key.length != 32) {
            throw new IllegalStateException("La clave de cifrado debe tener 256 bits");
        }
        this.secretKey = new SecretKeySpec(key, "AES");
    }

    public byte[] encrypt(String documentNumber, Long passengerId) {
        return encrypt(documentNumber, associatedData(passengerId));
    }

    public String decrypt(byte[] content, Long passengerId) {
        return decrypt(content, associatedData(passengerId));
    }

    public byte[] encryptReservationDocument(String documentNumber, Long reservationId, byte passengerNumber) {
        return encrypt(documentNumber, reservationAssociatedData(reservationId, passengerNumber));
    }

    public String decryptReservationDocument(byte[] content, Long reservationId, byte passengerNumber) {
        return decrypt(content, reservationAssociatedData(reservationId, passengerNumber));
    }

    public byte[] encryptApiDocument(String documentNumber, Long ticketId) {
        return encrypt(documentNumber, apiAssociatedData(ticketId));
    }

    public String decryptApiDocument(byte[] content, Long ticketId) {
        return decrypt(content, apiAssociatedData(ticketId));
    }

    private byte[] apiAssociatedData(Long ticketId) {
        return ByteBuffer.allocate(2 + Long.BYTES).put(VERSION).put(API_CONTEXT).putLong(ticketId).array();
    }

    private byte[] encrypt(String documentNumber, byte[] associatedData) {
        try {
            byte[] iv = new byte[IV_LENGTH];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(TAG_LENGTH, iv));
            cipher.updateAAD(associatedData);

            byte[] encrypted = cipher.doFinal(documentNumber.getBytes(StandardCharsets.UTF_8));

            return ByteBuffer.allocate(1 + iv.length + encrypted.length)
                    .put(VERSION)
                    .put(iv)
                    .put(encrypted)
                    .array();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se ha podido cifrar el documento", e);
        }
    }

    private String decrypt(byte[] content, byte[] associatedData) {
        if (content == null || content.length <= 1 + IV_LENGTH + TAG_LENGTH / 8 || content[0] != VERSION) {
            throw new IllegalStateException("Formato de documento cifrado inválido");
        }

        try {
            ByteBuffer buffer = ByteBuffer.wrap(content);
            buffer.get();

            byte[] iv = new byte[IV_LENGTH];
            buffer.get(iv);

            byte[] encrypted = new byte[buffer.remaining()];
            buffer.get(encrypted);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(TAG_LENGTH, iv));
            cipher.updateAAD(associatedData);

            return new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se ha podido descifrar el documento", e);
        }
    }

    private byte[] associatedData(Long passengerId) {
        return ByteBuffer.allocate(1 + Long.BYTES)
                .put(VERSION)
                .putLong(passengerId)
                .array();
    }

    private byte[] reservationAssociatedData(Long reservationId, byte passengerNumber) {
        return ByteBuffer.allocate(2 + Long.BYTES + 1)
                .put(VERSION)
                .put(RESERVATION_CONTEXT)
                .putLong(reservationId)
                .put(passengerNumber)
                .array();
    }
}
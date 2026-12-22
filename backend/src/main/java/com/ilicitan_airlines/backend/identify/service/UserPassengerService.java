package com.ilicitan_airlines.backend.identify.service;

import com.ilicitan_airlines.backend.identify.dto.user.request.UserPassengerDocumentRequest;
import com.ilicitan_airlines.backend.identify.dto.user.request.UserPassengerRequest;
import com.ilicitan_airlines.backend.identify.dto.user.response.UserPassengerDocumentDetailsResponse;
import com.ilicitan_airlines.backend.identify.dto.user.response.UserPassengerDocumentResponse;
import com.ilicitan_airlines.backend.identify.dto.user.response.UserPassengerResponse;
import com.ilicitan_airlines.backend.identify.entity.UserAccount;
import com.ilicitan_airlines.backend.identify.entity.UserPassenger;
import com.ilicitan_airlines.backend.identify.entity.UserPassengerDocument;
import com.ilicitan_airlines.backend.identify.repository.UserAccountRepository;
import com.ilicitan_airlines.backend.identify.repository.UserPassengerDocumentRepository;
import com.ilicitan_airlines.backend.identify.repository.UserPassengerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserPassengerService {
    private final UserAccountRepository userAccountRepository;
    private final UserPassengerRepository userPassengerRepository;
    private final UserPassengerDocumentRepository userPassengerDocumentRepository;
    private final PassengerDocumentCryptoService passengerDocumentCryptoService;

    @Transactional(readOnly = true)
    public List<UserPassengerResponse> getPassengers(Long userId) {
        return userPassengerRepository.findAllByUserAccount_IdOrderBySelfDescIdAsc(userId)
                .stream()
                .map(this::toPassengerResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserPassengerResponse getPassenger(Long userId, Long passengerId) {
        return toPassengerResponse(findPassenger(userId, passengerId));
    }

    @Transactional
    public UserPassengerResponse createPassenger(Long userId, UserPassengerRequest request) {
        UserAccount user = lockUser(userId);

        validateSelf(userId, null, request.self());

        UserPassenger passenger = UserPassenger.builder()
                .userAccount(user)
                .firstName(request.firstName().trim())
                .lastName(request.lastName().trim())
                .birthDate(request.birthDate())
                .gender(request.gender())
                .nationalityCountry(request.nationalityCountry())
                .self(request.self())
                .build();

        return toPassengerResponse(userPassengerRepository.save(passenger));
    }

    @Transactional
    public UserPassengerResponse updatePassenger(Long userId, Long passengerId, UserPassengerRequest request) {
        lockUser(userId);
        UserPassenger passenger = findPassenger(userId, passengerId);

        validateSelf(userId, passengerId, request.self());

        passenger.update(
                request.firstName().trim(),
                request.lastName().trim(),
                request.birthDate(),
                request.gender(),
                request.nationalityCountry(),
                request.self()
        );

        return toPassengerResponse(passenger);
    }

    @Transactional
    public void deletePassenger(Long userId, Long passengerId) {
        lockUser(userId);
        userPassengerRepository.delete(findPassenger(userId, passengerId));
    }

    @Transactional(readOnly = true)
    public List<UserPassengerDocumentResponse> getDocuments(Long userId, Long passengerId) {
        findPassenger(userId, passengerId);

        return userPassengerDocumentRepository
                .findAllByUserPassenger_IdAndUserPassenger_UserAccount_IdOrderByIdAsc(passengerId, userId)
                .stream()
                .map(this::toDocumentResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserPassengerDocumentDetailsResponse getDocument(Long userId, Long passengerId, Long documentId) {
        UserPassengerDocument document = findDocument(userId, passengerId, documentId);

        return new UserPassengerDocumentDetailsResponse(
                document.getId(),
                document.getDocumentType(),
                passengerDocumentCryptoService.decrypt(document.getDocumentNumberEncrypted(), passengerId),
                document.getIssuingCountry(),
                document.getDocumentExpiryDate()
        );
    }

    @Transactional
    public UserPassengerDocumentResponse createDocument(Long userId, Long passengerId, UserPassengerDocumentRequest request) {
        UserPassenger passenger = findPassenger(userId, passengerId);

        UserPassengerDocument document = UserPassengerDocument.builder()
                .userPassenger(passenger)
                .documentType(request.documentType())
                .documentNumberEncrypted(passengerDocumentCryptoService.encrypt(request.documentNumber().trim(), passengerId))
                .issuingCountry(request.issuingCountry())
                .documentExpiryDate(request.documentExpiryDate())
                .build();

        return toDocumentResponse(userPassengerDocumentRepository.save(document));
    }

    @Transactional
    public UserPassengerDocumentResponse updateDocument(Long userId, Long passengerId, Long documentId, UserPassengerDocumentRequest request) {
        UserPassengerDocument document = findDocument(userId, passengerId, documentId);

        document.update(
                request.documentType(),
                passengerDocumentCryptoService.encrypt(request.documentNumber().trim(), passengerId),
                request.issuingCountry(),
                request.documentExpiryDate()
        );

        return toDocumentResponse(document);
    }

    @Transactional
    public void deleteDocument(Long userId, Long passengerId, Long documentId) {
        userPassengerDocumentRepository.delete(findDocument(userId, passengerId, documentId));
    }

    private UserAccount lockUser(Long userId) {
        return userAccountRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private UserPassenger findPassenger(Long userId, Long passengerId) {
        return userPassengerRepository.findByIdAndUserAccount_Id(passengerId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pasajero no encontrado"));
    }

    private UserPassengerDocument findDocument(Long userId, Long passengerId, Long documentId) {
        return userPassengerDocumentRepository.findByIdAndUserPassenger_IdAndUserPassenger_UserAccount_Id(documentId, passengerId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Documento no encontrado"));
    }

    private void validateSelf(Long userId, Long passengerId, boolean self) {
        if (!self) return;

        userPassengerRepository.findByUserAccount_IdAndSelfTrue(userId)
                .filter(passenger -> !passenger.getId().equals(passengerId))
                .ifPresent(passenger -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un perfil de viaje propio");
                });
    }

    private UserPassengerResponse toPassengerResponse(UserPassenger passenger) {
        return new UserPassengerResponse(
                passenger.getId(),
                passenger.getFirstName(),
                passenger.getLastName(),
                passenger.getBirthDate(),
                passenger.getGender(),
                passenger.getNationalityCountry(),
                passenger.isSelf()
        );
    }

    private UserPassengerDocumentResponse toDocumentResponse(UserPassengerDocument document) {
        String documentNumber = passengerDocumentCryptoService.decrypt(
                document.getDocumentNumberEncrypted(),
                document.getUserPassenger().getId()
        );

        return new UserPassengerDocumentResponse(
                document.getId(),
                document.getDocumentType(),
                maskDocumentNumber(documentNumber),
                document.getIssuingCountry(),
                document.getDocumentExpiryDate()
        );
    }

    private String maskDocumentNumber(String documentNumber) {
        int length = documentNumber.length();
        if (length <= 4) return "•".repeat(length);
        return "•".repeat(length - 4) + documentNumber.substring(length - 4);
    }
}
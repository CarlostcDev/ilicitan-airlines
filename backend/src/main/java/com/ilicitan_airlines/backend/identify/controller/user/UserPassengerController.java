package com.ilicitan_airlines.backend.identify.controller.user;

import com.ilicitan_airlines.backend.identify.dto.user.request.UserPassengerDocumentRequest;
import com.ilicitan_airlines.backend.identify.dto.user.request.UserPassengerRequest;
import com.ilicitan_airlines.backend.identify.dto.user.response.UserPassengerDocumentDetailsResponse;
import com.ilicitan_airlines.backend.identify.dto.user.response.UserPassengerDocumentResponse;
import com.ilicitan_airlines.backend.identify.dto.user.response.UserPassengerResponse;
import com.ilicitan_airlines.backend.identify.service.UserPassengerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/user-accounts/me/passengers")
@Tag(name = "User Passengers", description = "Management of saved passengers and travel documents")
public class UserPassengerController {
    private final UserPassengerService userPassengerService;

    @GetMapping
    @Operation(summary = "Obtener los pasajeros guardados")
    public List<UserPassengerResponse> getPassengers(@AuthenticationPrincipal Jwt jwt) {
        return userPassengerService.getPassengers(getUserId(jwt));
    }

    @GetMapping("/{passengerId}")
    @Operation(summary = "Obtener un pasajero guardado")
    public UserPassengerResponse getPassenger(@AuthenticationPrincipal Jwt jwt,
                                              @PathVariable Long passengerId) {
        return userPassengerService.getPassenger(getUserId(jwt), passengerId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Guardar un pasajero")
    public UserPassengerResponse createPassenger(@AuthenticationPrincipal Jwt jwt,
                                                 @Valid @RequestBody UserPassengerRequest request) {
        return userPassengerService.createPassenger(getUserId(jwt), request);
    }

    @PutMapping("/{passengerId}")
    @Operation(summary = "Actualizar un pasajero guardado")
    public UserPassengerResponse updatePassenger(@AuthenticationPrincipal Jwt jwt,
                                                 @PathVariable Long passengerId,
                                                 @Valid @RequestBody UserPassengerRequest request) {
        return userPassengerService.updatePassenger(getUserId(jwt), passengerId, request);
    }

    @DeleteMapping("/{passengerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un pasajero guardado")
    public void deletePassenger(@AuthenticationPrincipal Jwt jwt,
                                @PathVariable Long passengerId) {
        userPassengerService.deletePassenger(getUserId(jwt), passengerId);
    }

    @GetMapping("/{passengerId}/documents")
    @Operation(summary = "Obtener los documentos de un pasajero")
    public List<UserPassengerDocumentResponse> getDocuments(@AuthenticationPrincipal Jwt jwt,
                                                            @PathVariable Long passengerId) {
        return userPassengerService.getDocuments(getUserId(jwt), passengerId);
    }

    @GetMapping("/{passengerId}/documents/{documentId}")
    @Operation(summary = "Obtener los datos completos de un documento")
    public ResponseEntity<UserPassengerDocumentDetailsResponse> getDocument(@AuthenticationPrincipal Jwt jwt,
                                                                            @PathVariable Long passengerId,
                                                                            @PathVariable Long documentId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(userPassengerService.getDocument(getUserId(jwt), passengerId, documentId));
    }

    @PostMapping("/{passengerId}/documents")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Guardar un documento de viaje")
    public UserPassengerDocumentResponse createDocument(@AuthenticationPrincipal Jwt jwt,
                                                        @PathVariable Long passengerId,
                                                        @Valid @RequestBody UserPassengerDocumentRequest request) {
        return userPassengerService.createDocument(getUserId(jwt), passengerId, request);
    }

    @PutMapping("/{passengerId}/documents/{documentId}")
    @Operation(summary = "Actualizar un documento de viaje")
    public UserPassengerDocumentResponse updateDocument(@AuthenticationPrincipal Jwt jwt,
                                                        @PathVariable Long passengerId,
                                                        @PathVariable Long documentId,
                                                        @Valid @RequestBody UserPassengerDocumentRequest request) {
        return userPassengerService.updateDocument(getUserId(jwt), passengerId, documentId, request);
    }

    @DeleteMapping("/{passengerId}/documents/{documentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un documento de viaje")
    public void deleteDocument(@AuthenticationPrincipal Jwt jwt,
                               @PathVariable Long passengerId,
                               @PathVariable Long documentId) {
        userPassengerService.deleteDocument(getUserId(jwt), passengerId, documentId);
    }

    private Long getUserId(Jwt jwt) {
        if (jwt == null || jwt.getSubject() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        try {
            return Long.valueOf(jwt.getSubject());
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }
}
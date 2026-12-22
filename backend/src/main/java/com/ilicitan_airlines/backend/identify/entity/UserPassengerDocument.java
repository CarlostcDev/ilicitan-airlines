package com.ilicitan_airlines.backend.identify.entity;

import com.ilicitan_airlines.backend.global.enums.DocumentType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Table(name = "user_passenger_document")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserPassengerDocument {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_passenger_id", nullable = false)
    private UserPassenger userPassenger;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false)
    private DocumentType documentType;

    @NotNull
    @Size(min = 1, max = 512)
    @Column(name = "document_number_encrypted", nullable = false, length = 512)
    private byte[] documentNumberEncrypted;

    @NotBlank
    @Pattern(regexp = "[A-Z]{2}")
    @Column(name = "issuing_country", nullable = false, length = 2)
    private String issuingCountry;

    @Column(name = "document_expiry_date")
    private LocalDate documentExpiryDate;

    @Column(name = "created_at", insertable = false, updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false, nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public UserPassengerDocument(UserPassenger userPassenger, DocumentType documentType,
                                 byte[] documentNumberEncrypted, String issuingCountry,
                                 LocalDate documentExpiryDate) {
        this.userPassenger = userPassenger;
        this.documentType = documentType;
        this.documentNumberEncrypted = documentNumberEncrypted;
        this.issuingCountry = issuingCountry;
        this.documentExpiryDate = documentExpiryDate;
    }

    public void update(DocumentType documentType, byte[] documentNumberEncrypted,
                       String issuingCountry, LocalDate documentExpiryDate) {
        this.documentType = documentType;
        this.documentNumberEncrypted = documentNumberEncrypted;
        this.issuingCountry = issuingCountry;
        this.documentExpiryDate = documentExpiryDate;
    }
}
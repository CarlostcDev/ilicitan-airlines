package com.ilicitan_airlines.backend.identify.entity;

import com.ilicitan_airlines.backend.global.enums.Gender;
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
@Table(name = "user_passenger")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserPassenger {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserAccount userAccount;

    @NotBlank
    @Size(max = 50)
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @NotBlank
    @Size(max = 100)
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @PastOrPresent
    @Column(name = "birth_date")
    private LocalDate birthDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false)
    private Gender gender;

    @Pattern(regexp = "[A-Z]{2}")
    @Column(name = "nationality_country", length = 2)
    private String nationalityCountry;

    @Column(name = "is_self", nullable = false)
    private boolean self;

    @Column(name = "created_at", insertable = false, updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false, nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public UserPassenger(UserAccount userAccount, String firstName, String lastName, LocalDate birthDate,
                         Gender gender, String nationalityCountry, boolean self) {
        this.userAccount = userAccount;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.gender = gender != null ? gender : Gender.UNSPECIFIED;
        this.nationalityCountry = nationalityCountry;
        this.self = self;
    }

    public void update(String firstName, String lastName, LocalDate birthDate,
                       Gender gender, String nationalityCountry, boolean self) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.gender = gender != null ? gender : Gender.UNSPECIFIED;
        this.nationalityCountry = nationalityCountry;
        this.self = self;
    }
}
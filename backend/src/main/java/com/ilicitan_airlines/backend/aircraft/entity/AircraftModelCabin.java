package com.ilicitan_airlines.backend.aircraft.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Getter
@Table(name = "aircraft_model_cabin")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AircraftModelCabin {
    @EmbeddedId
    private AircraftModelCabinId id;

    @MapsId("aircraftModelId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aircraft_model_id")
    private AircraftModel aircraftModel;

    @MapsId("cabinClassId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cabin_class_id")
    private CabinClass cabinClass;

    @NotNull
    @Positive
    @Column(name = "seat_count", nullable = false)
    private Short seatCount;

    @NotBlank
    @Pattern(regexp = "[A-Z]{1,10}")
    @Column(name = "seat_letters", nullable = false, length = 10)
    private String seatLetters;
}

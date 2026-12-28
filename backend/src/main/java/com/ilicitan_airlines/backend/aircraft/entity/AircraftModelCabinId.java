package com.ilicitan_airlines.backend.aircraft.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;
import java.io.Serializable;

@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class AircraftModelCabinId implements Serializable {
    @Column(name = "aircraft_model_id")
    private Long aircraftModelId;

    @Column(name = "cabin_class_id")
    private Long cabinClassId;
}

package com.ilicitan_airlines.backend.flight.entity;

import com.ilicitan_airlines.backend.aircraft.entity.CabinClass;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Getter
@Table(name = "flight_fare")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FlightFare {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cabin_class_id", nullable = false)
    private CabinClass cabinClass;

    @NotNull
    @PositiveOrZero
    @Column(name = "base_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;

    @NotNull
    @PositiveOrZero
    @Column(name = "baggage_allowance_kg", nullable = false, precision = 5, scale = 2)
    private BigDecimal baggageAllowance;

    @Builder
    public FlightFare(Flight flight, CabinClass cabinClass, BigDecimal basePrice, BigDecimal baggageAllowance) {
        this.flight = flight;
        this.cabinClass = cabinClass;
        this.basePrice = basePrice;
        this.baggageAllowance = baggageAllowance != null ? baggageAllowance : BigDecimal.valueOf(7);
    }
}

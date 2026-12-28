package com.ilicitan_airlines.backend.aircraft.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Getter
@Table(name = "cabin_class")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CabinClass {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 30)
    @Pattern(regexp = "^[A-Z][A-Z0-9_]*$")
    @Column(name = "code", nullable = false, length = 30)
    private String code;

    @NotBlank
    @Size(max= 50)
    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @NotNull
    @PositiveOrZero
    @Column(name = "seat_selection_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal seatSelectionPrice;

    @Builder
    public CabinClass(String code, String name, BigDecimal seatSelectionPrice) {
        this.code = code;
        this.name = name;
        this.seatSelectionPrice = seatSelectionPrice != null ? seatSelectionPrice : BigDecimal.ZERO;
    }
}
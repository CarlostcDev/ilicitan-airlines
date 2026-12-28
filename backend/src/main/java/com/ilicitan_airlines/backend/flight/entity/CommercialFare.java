package com.ilicitan_airlines.backend.flight.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Getter
@Table(name = "commercial_fare")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CommercialFare {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 30)
    @Column(name = "code", nullable = false, unique = true, length = 30)
    private String code;

    @NotNull
    @PositiveOrZero
    @Column(name = "surcharge", nullable = false, precision = 10, scale = 2)
    private BigDecimal surcharge;

    @NotNull
    @Column(name = "refundable", nullable = false)
    private Boolean refundable;

    @NotNull
    @Column(name = "changeable", nullable = false)
    private Boolean changeable;

    @NotNull
    @Column(name = "starlink", nullable = false)
    private Boolean starlink;

    @NotNull
    @Column(name = "free_seat_selection", nullable = false)
    private Boolean freeSeatSelection;

    @NotNull
    @Column(name = "free_meal", nullable = false)
    private Boolean freeMeal;

    public BigDecimal priceFor(BigDecimal basePrice) {
        return basePrice.add(surcharge);
    }

    public BigDecimal seatPrice(BigDecimal price) {
        return freeSeatSelection ? BigDecimal.ZERO : price;
    }
}

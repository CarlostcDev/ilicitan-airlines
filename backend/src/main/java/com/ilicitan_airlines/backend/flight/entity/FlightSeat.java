package com.ilicitan_airlines.backend.flight.entity;

import com.ilicitan_airlines.backend.aircraft.entity.Aircraft;
import com.ilicitan_airlines.backend.aircraft.entity.Seat;
import com.ilicitan_airlines.backend.flight.enums.FlightSeatStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.*;

@Entity
@Getter
@Table(name = "flight_seat")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FlightSeat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aircraft_id", nullable = false)
    private Aircraft aircraft;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private FlightSeatStatus status;

    @PositiveOrZero
    @Column(name = "extra_price", precision = 10, scale = 2)
    private BigDecimal extraPrice;

    @Builder
    public FlightSeat(Flight flight, Seat seat, FlightSeatStatus status, BigDecimal extraPrice) {
        this.flight = flight;
        this.seat = seat;
        this.aircraft = flight.getAircraft();
        this.status = status != null ? status : FlightSeatStatus.AVAILABLE;
        this.extraPrice = extraPrice;
    }
}

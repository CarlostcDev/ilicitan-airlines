package com.ilicitan_airlines.backend.information.entity;

import com.ilicitan_airlines.backend.flight.entity.FlightSeat;
import com.ilicitan_airlines.backend.information.enums.TicketStatus;
import com.ilicitan_airlines.backend.reservation.entity.ReservationFlight;
import com.ilicitan_airlines.backend.reservation.entity.ReservationPassenger;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Table(name = "ticket")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_flight_id", nullable = false)
    private ReservationFlight reservationFlight;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_passenger_id", nullable = false)
    private ReservationPassenger reservationPassenger;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flight_seat_id")
    private FlightSeat flightSeat;

    @NotBlank
    @Pattern(regexp = "[0-9]{13}")
    @Column(name = "ticket_number", nullable = false, length = 13)
    private String ticketNumber;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TicketStatus status;

    @NotNull
    @PositiveOrZero
    @Column(name = "base_fare", nullable = false, precision = 10, scale = 2)
    private BigDecimal baseFare;

    @NotNull
    @PositiveOrZero
    @Column(name = "taxes", nullable = false, precision = 10, scale = 2)
    private BigDecimal taxes;

    @NotNull
    @PositiveOrZero
    @Column(name = "seat_selection_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal seatSelectionPrice;

    @PositiveOrZero
    @Column(name = "total_amount", insertable = false, updatable = false, nullable = false)
    private BigDecimal totalAmount;

    @Column(name = "created_at", insertable = false, updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @Builder
    public Ticket(ReservationFlight reservationFlight, ReservationPassenger reservationPassenger, FlightSeat flightSeat,
                  String ticketNumber, TicketStatus status, BigDecimal baseFare, BigDecimal taxes, BigDecimal seatSelectionPrice) {
        this.reservationFlight = reservationFlight;
        this.reservationPassenger = reservationPassenger;
        this.flightSeat = flightSeat;
        this.ticketNumber = ticketNumber;
        this.status = status != null ? status : TicketStatus.PENDING;
        this.baseFare = baseFare != null ? baseFare : BigDecimal.ZERO;
        this.taxes = taxes != null ? taxes : BigDecimal.ZERO;
        this.seatSelectionPrice = seatSelectionPrice != null ? seatSelectionPrice : BigDecimal.ZERO;
    }

    public void assignSeat(FlightSeat seat) {
        if (status != TicketStatus.CONFIRMED || flightSeat != null || seat == null) {
            throw new IllegalStateException("No se puede asignar el asiento al billete");
        }
        this.flightSeat = seat;
        this.seatSelectionPrice = BigDecimal.ZERO;
    }

    public void checkIn() {
        if (status != TicketStatus.CONFIRMED || flightSeat == null) throw new IllegalStateException("El billete no admite check-in");
        status = TicketStatus.CHECKED_IN;
    }

    public void board() {
        if (status != TicketStatus.CHECKED_IN) throw new IllegalStateException("El billete no admite embarque");
        status = TicketStatus.BOARDED;
    }

    public void cancelConfirmed() {
        if (status != TicketStatus.CONFIRMED) throw new IllegalStateException("El billete no admite cancelación");
        status = TicketStatus.CANCELLED;
    }

    public void cancelPending() {
        if (status != TicketStatus.PENDING) {
            throw new IllegalStateException("El billete no está pendiente");
        }
        this.status = TicketStatus.CANCELLED;
    }

    public void confirmPending() {
        if (status != TicketStatus.PENDING) {
            throw new IllegalStateException("El billete no está pendiente");
        }
        this.status = TicketStatus.CONFIRMED;
    }
}

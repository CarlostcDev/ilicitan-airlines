package com.ilicitan_airlines.backend.information.entity;

import com.ilicitan_airlines.backend.global.validation.CheckinValidator;
import com.ilicitan_airlines.backend.information.enums.CheckinStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@Table(name = "checkin")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Checkin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false, unique = true)
    private Ticket ticket;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private CheckinStatus status;

    @Column(name = "checked_in_at_utc")
    private LocalDateTime checkedIn;

    @Column(name = "created_at", insertable = false, updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false, nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public Checkin(Ticket ticket, CheckinStatus status, LocalDateTime checkedIn) {
        this.ticket = ticket;
        this.status = status != null ? status : CheckinStatus.INACTIVE;
        this.checkedIn = checkedIn;
        CheckinValidator.validateCheckin(this.status, this.checkedIn);
    }

    public void complete(LocalDateTime now) {
        if (status != CheckinStatus.INACTIVE && status != CheckinStatus.OPEN) {
            throw new IllegalStateException("El check-in no se puede completar");
        }
        status = CheckinStatus.COMPLETED;
        checkedIn = now;
    }

    public void cancelUncompleted() {
        if (status == CheckinStatus.COMPLETED) throw new IllegalStateException("El check-in ya se ha completado");
        status = CheckinStatus.CANCELLED;
        checkedIn = null;
    }
}

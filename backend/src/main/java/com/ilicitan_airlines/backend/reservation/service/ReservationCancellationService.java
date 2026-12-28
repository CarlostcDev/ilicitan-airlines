package com.ilicitan_airlines.backend.reservation.service;

import com.ilicitan_airlines.backend.flight.repository.FlightRepository;
import com.ilicitan_airlines.backend.information.entity.Checkin;
import com.ilicitan_airlines.backend.information.entity.Ticket;
import com.ilicitan_airlines.backend.information.enums.CheckinStatus;
import com.ilicitan_airlines.backend.information.repository.CheckinRepository;
import com.ilicitan_airlines.backend.information.repository.TicketRepository;
import com.ilicitan_airlines.backend.payment.entity.PaymentRefund;
import com.ilicitan_airlines.backend.payment.enums.PaymentStatus;
import com.ilicitan_airlines.backend.payment.mapper.RefundMapper;
import com.ilicitan_airlines.backend.payment.repository.PaymentRefundRepository;
import com.ilicitan_airlines.backend.payment.repository.PaymentRepository;
import com.ilicitan_airlines.backend.reservation.dto.user.response.ReservationCancellationResponse;
import com.ilicitan_airlines.backend.reservation.entity.ReservationFlight;
import com.ilicitan_airlines.backend.reservation.enums.ReservationStatus;
import com.ilicitan_airlines.backend.reservation.repository.ReservationFlightRepository;
import com.ilicitan_airlines.backend.reservation.validation.ReservationCancellationValidator;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
public class ReservationCancellationService {
    private final ReservationAccessService accessService;
    private final ReservationFlightRepository reservationFlightRepository;
    private final FlightRepository flightRepository;
    private final TicketRepository ticketRepository;
    private final CheckinRepository checkinRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentRefundRepository refundRepository;
    private final EntityManager entityManager;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ReservationCancellationResponse cancel(Long reservationId, Jwt jwt, String token) {
        var reservation = accessService.lockAccess(reservationId, jwt, token);
        var payment = paymentRepository.findByReservationIdForUpdate(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "La reserva no dispone de un pago asociado"));
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            return new ReservationCancellationResponse(reservationId, reservation.getStatus(), refundRepository.findByPayment_Id(payment.getId())
                    .map(RefundMapper::toResponse).orElse(null));
        }
        var segments = reservationFlightRepository.findAllByReservation_IdOrderBySegmentNumber(reservationId);
        for (Long flightId : segments.stream().map(segment -> segment.getFlight().getId()).distinct().sorted().toList()) {
            var flight = flightRepository.findByIdForUpdate(flightId).orElseThrow();
            entityManager.refresh(flight);
        }
        var tickets = ticketRepository.findAllByReservationFlight_Reservation_Id(reservationId);
        if (payment.getStatus() != PaymentStatus.COMPLETED || !ReservationCancellationValidator.canCancel(reservation, segments, tickets)
                || checkinRepository.existsByTicket_ReservationFlight_Reservation_IdAndStatus(reservationId, CheckinStatus.COMPLETED)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede cancelar una reserva con check-in realizado o vuelo iniciado");
        }
        BigDecimal refundableAmount = segments.stream().filter(segment -> segment.getCommercialFare().getRefundable())
                .map(ReservationFlight::getPriceAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (refundableAmount.compareTo(payment.getAmount()) > 0) throw new IllegalStateException("El reembolso supera el pago original");
        var checkins = checkinRepository.findAllByTicket_IdIn(tickets.stream().map(Ticket::getId).toList());
        checkins.forEach(Checkin::cancelUncompleted);
        tickets.forEach(Ticket::cancelConfirmed);
        segments.forEach(ReservationFlight::cancelConfirmed);
        reservation.cancelConfirmed();
        PaymentRefund refund = refundableAmount.signum() > 0 ? refundRepository.save(PaymentRefund.builder()
                .payment(payment).amount(refundableAmount).now(LocalDateTime.now(ZoneOffset.UTC)).build()) : null;
        return new ReservationCancellationResponse(reservationId, reservation.getStatus(), refund == null ? null : RefundMapper.toResponse(refund));
    }
}

package com.ilicitan_airlines.backend.reservation.service;

import com.ilicitan_airlines.backend.information.enums.CheckinStatus;
import com.ilicitan_airlines.backend.information.repository.CheckinRepository;
import com.ilicitan_airlines.backend.information.repository.BaggageRepository;
import com.ilicitan_airlines.backend.information.repository.TicketRepository;
import com.ilicitan_airlines.backend.payment.repository.PaymentRefundRepository;
import com.ilicitan_airlines.backend.payment.enums.PaymentStatus;
import com.ilicitan_airlines.backend.information.entity.Baggage;
import com.ilicitan_airlines.backend.payment.repository.PaymentRepository;
import com.ilicitan_airlines.backend.payment.mapper.RefundMapper;
import com.ilicitan_airlines.backend.reservation.dto.user.response.*;
import com.ilicitan_airlines.backend.reservation.entity.Reservation;
import com.ilicitan_airlines.backend.reservation.entity.ReservationFlight;
import com.ilicitan_airlines.backend.reservation.mapper.ReservationMapper;
import com.ilicitan_airlines.backend.reservation.repository.*;
import com.ilicitan_airlines.backend.reservation.validation.ReservationCancellationValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationQueryService {
    private final ReservationRepository reservationRepository;
    private final ReservationFlightRepository reservationFlightRepository;
    private final ReservationPassengerRepository reservationPassengerRepository;
    private final TicketRepository ticketRepository;
    private final CheckinRepository checkinRepository;
    private final BaggageRepository baggageRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentRefundRepository refundRepository;
    private final ReservationAccessService accessService;

    public ReservationPageResponse getReservations(Jwt jwt, int page, int size) {
        if (page < 0 || size < 1 || size > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Paginación inválida");
        var reservations = reservationRepository.findAllByUserAccount_Id(ReservationAccessService.userId(jwt),
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id")));
        var ids = reservations.stream().map(Reservation::getId).toList();
        var segments = ids.isEmpty() ? List.<ReservationFlight>of() : reservationFlightRepository.findAllByReservation_IdInOrderBySegmentNumber(ids);
        var checked = checkedSegments(segments);
        var groups = segments.stream().collect(Collectors.groupingBy(segment -> segment.getReservation().getId()));
        var responses = reservations.stream().map(reservation -> ReservationMapper.toSummary(reservation,
                groups.getOrDefault(reservation.getId(), List.of()).stream()
                        .map(segment -> ReservationMapper.toFlight(segment, checked.contains(segment.getId()))).toList())).toList();
        return new ReservationPageResponse(responses, page, size, reservations.getTotalElements(), reservations.getTotalPages());
    }

    public ReservationDetailResponse getReservation(Long id, Jwt jwt, String token) {
        Reservation reservation = accessService.requireAccess(id, jwt, token);
        var segments = reservationFlightRepository.findAllByReservation_IdOrderBySegmentNumber(id);
        var checked = checkedSegments(segments);
        var passengers = reservationPassengerRepository.findAllByReservation_IdOrderByPassengerNumber(id);
        var tickets = ticketRepository.findAllByReservationFlight_Reservation_IdOrderByReservationPassenger_PassengerNumber(id);
        var ticketIds = tickets.stream().map(ticket -> ticket.getId()).toList();
        var baggages = ticketIds.isEmpty() ? List.<Baggage>of() : baggageRepository.findAllByTicket_IdIn(ticketIds);
        var baggageByTicket = baggages.stream().collect(Collectors.groupingBy(baggage -> baggage.getTicket().getId()));
        var payment = paymentRepository.findByReservation_Id(id).orElse(null);
        return new ReservationDetailResponse(ReservationMapper.toSummary(reservation, segments.stream()
                .map(segment -> ReservationMapper.toFlight(segment, checked.contains(segment.getId()))).toList()),
                payment == null ? null : payment.getStatus(), payment != null && payment.getStatus() == PaymentStatus.COMPLETED
                        && ReservationCancellationValidator.canCancel(reservation, segments, tickets)
                        && !checkinRepository.existsByTicket_ReservationFlight_Reservation_IdAndStatus(id, CheckinStatus.COMPLETED),
                passengers.stream().map(ReservationMapper::toPassenger).toList(), tickets.stream()
                .map(ticket -> ReservationMapper.toTicket(ticket, baggageByTicket.getOrDefault(ticket.getId(), List.of()))).toList(),
                payment == null ? null : refundRepository.findByPayment_Id(payment.getId()).map(RefundMapper::toResponse).orElse(null));
    }

    private Set<Long> checkedSegments(List<ReservationFlight> segments) {
        return segments.isEmpty() ? Set.of() : Set.copyOf(ticketRepository.findCheckedInSegmentIds(segments.stream().map(ReservationFlight::getId).toList()));
    }
}

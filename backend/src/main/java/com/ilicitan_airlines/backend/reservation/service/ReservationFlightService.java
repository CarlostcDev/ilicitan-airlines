package com.ilicitan_airlines.backend.reservation.service;

import com.ilicitan_airlines.backend.information.repository.TicketRepository;
import com.ilicitan_airlines.backend.reservation.dto.user.response.ReservationFlightResponse;
import com.ilicitan_airlines.backend.reservation.entity.ReservationFlight;
import com.ilicitan_airlines.backend.reservation.mapper.ReservationMapper;
import com.ilicitan_airlines.backend.reservation.repository.ReservationFlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationFlightService {
    private final ReservationFlightRepository reservationFlightRepository;
    private final TicketRepository ticketRepository;
    private final ReservationAccessService accessService;

    public List<ReservationFlightResponse> getAll(Long reservationId, Jwt jwt, String token) {
        accessService.requireAccess(reservationId, jwt, token);
        var segments = reservationFlightRepository.findAllByReservation_IdOrderBySegmentNumber(reservationId);
        if (segments.isEmpty()) return List.of();
        Set<Long> checked = Set.copyOf(ticketRepository.findCheckedInSegmentIds(segments.stream().map(ReservationFlight::getId).toList()));
        return segments.stream().map(segment -> ReservationMapper.toFlight(segment, checked.contains(segment.getId()))).toList();
    }

    public ReservationFlightResponse get(Long reservationId, Long segmentId, Jwt jwt, String token) {
        accessService.requireAccess(reservationId, jwt, token);
        var segment = reservationFlightRepository.findByIdAndReservation_Id(segmentId, reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trayecto no encontrado"));
        return ReservationMapper.toFlight(segment, !ticketRepository.findCheckedInSegmentIds(List.of(segmentId)).isEmpty());
    }
}

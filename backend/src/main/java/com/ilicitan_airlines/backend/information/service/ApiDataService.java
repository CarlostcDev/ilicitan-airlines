package com.ilicitan_airlines.backend.information.service;

import com.ilicitan_airlines.backend.flight.enums.FlightStatus;
import com.ilicitan_airlines.backend.identify.service.PassengerDocumentCryptoService;
import com.ilicitan_airlines.backend.information.dto.user.request.ApiDataRequest;
import com.ilicitan_airlines.backend.information.dto.user.response.ApiDataResponse;
import com.ilicitan_airlines.backend.information.entity.ApiData;
import com.ilicitan_airlines.backend.information.entity.Ticket;
import com.ilicitan_airlines.backend.information.enums.TicketStatus;
import com.ilicitan_airlines.backend.information.repository.ApiDataRepository;
import com.ilicitan_airlines.backend.information.repository.TicketRepository;
import com.ilicitan_airlines.backend.reservation.enums.ReservationStatus;
import com.ilicitan_airlines.backend.reservation.service.ReservationAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ApiDataService {
    private static final Set<String> COUNTRIES = Set.of(Locale.getISOCountries());
    private final ApiDataRepository apiDataRepository;
    private final TicketRepository ticketRepository;
    private final ReservationAccessService accessService;
    private final PassengerDocumentCryptoService cryptoService;

    @Transactional(readOnly = true)
    public ApiDataResponse get(Long reservationId, Long ticketId, Jwt jwt, String token) {
        accessService.requireAccess(reservationId, jwt, token);
        Ticket ticket = requireTicket(reservationId, ticketId);
        ApiDataRequest data = currentData(ticket);
        return toResponse(ticket, data);
    }

    @Transactional
    public ApiDataResponse update(Long reservationId, Long ticketId, ApiDataRequest request, Jwt jwt, String token) {
        accessService.lockAccess(reservationId, jwt, token);
        Ticket ticket = requireTicket(reservationId, ticketId);
        if (!editable(ticket)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Los datos de viaje ya no se pueden modificar");
        validate(ticket, request);
        save(ticket, request);
        return toResponse(ticket, request);
    }

    public ApiDataRequest ensureForCheckin(Ticket ticket) {
        ApiDataRequest data = currentData(ticket);
        validate(ticket, data);
        if (apiDataRepository.findByTicket_Id(ticket.getId()).isEmpty()) save(ticket, data);
        return data;
    }

    private Ticket requireTicket(Long reservationId, Long ticketId) {
        return ticketRepository.findByIdAndReservationFlight_Reservation_Id(ticketId, reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Billete no encontrado"));
    }

    private ApiDataRequest currentData(Ticket ticket) {
        return apiDataRepository.findByTicket_Id(ticket.getId()).map(data -> new ApiDataRequest(data.getDocumentType(),
                cryptoService.decryptApiDocument(data.getDocumentNumberEncrypted(), ticket.getId()), data.getIssuingCountry(),
                data.getNationalityCountry(), data.getDocumentExpiryDate(), data.getBirthDate(), data.getGender())).orElseGet(() -> {
            var passenger = ticket.getReservationPassenger();
            String number = passenger.getDocumentNumberEncrypted() == null ? null : cryptoService.decryptReservationDocument(
                    passenger.getDocumentNumberEncrypted(), passenger.getReservation().getId(), passenger.getPassengerNumber());
            return new ApiDataRequest(passenger.getDocumentType(), number, passenger.getIssuingCountry(), passenger.getNationalityCountry(),
                    passenger.getDocumentExpiryDate(), passenger.getBirthDate(), passenger.getGender());
        });
    }

    private void save(Ticket ticket, ApiDataRequest data) {
        byte[] encrypted = cryptoService.encryptApiDocument(data.documentNumber().trim(), ticket.getId());
        ApiData api = apiDataRepository.findByTicket_Id(ticket.getId()).orElseGet(() -> ApiData.builder().ticket(ticket)
                .documentType(data.documentType()).documentNumberEncrypted(encrypted).issuingCountry(data.issuingCountry())
                .nationalityCountry(data.nationalityCountry()).documentExpiryDate(data.documentExpiryDate()).birthDate(data.birthDate())
                .gender(data.gender()).build());
        if (api.getId() != null) api.update(data.documentType(), encrypted, data.issuingCountry(), data.nationalityCountry(),
                data.documentExpiryDate(), data.birthDate(), data.gender());
        apiDataRepository.save(api);
    }

    private static void validate(Ticket ticket, ApiDataRequest data) {
        if (data.documentType() == null || data.documentNumber() == null || data.documentNumber().isBlank() || data.documentNumber().length() > 50
                || data.birthDate() == null || data.gender() == null || data.documentExpiryDate() == null
                || data.issuingCountry() == null || data.nationalityCountry() == null
                || !COUNTRIES.contains(data.issuingCountry()) || !COUNTRIES.contains(data.nationalityCountry())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Los datos de viaje del pasajero están incompletos");
        }
        var flight = ticket.getReservationFlight().getFlight();
        LocalDate departure = flight.getScheduledDepartureUtc().atOffset(ZoneOffset.UTC).atZoneSameInstant(ZoneId.of(flight.getOrigin().getTimezone())).toLocalDate();
        LocalDate arrival = (flight.getEstimatedArrivalUtc() != null ? flight.getEstimatedArrivalUtc() : flight.getScheduledArrivalUtc())
                .atOffset(ZoneOffset.UTC).atZoneSameInstant(ZoneId.of(flight.getDestination().getTimezone())).toLocalDate();
        if (data.birthDate().isAfter(departure) || data.birthDate().isAfter(LocalDate.now(ZoneOffset.UTC)) || data.documentExpiryDate().isBefore(arrival)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Fecha de nacimiento o caducidad inválida");
        }
        boolean originalAdult = Period.between(ticket.getReservationPassenger().getBirthDate(), departure).getYears() >= 13;
        if (originalAdult != (Period.between(data.birthDate(), departure).getYears() >= 13)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La edad no coincide con la categoría del pasajero reservado");
        }
    }

    private static boolean editable(Ticket ticket) {
        var flight = ticket.getReservationFlight().getFlight();
        return ticket.getStatus() == TicketStatus.CONFIRMED && ticket.getReservationPassenger().getReservation().getStatus() == ReservationStatus.CONFIRMED
                && (flight.getStatus() == FlightStatus.SCHEDULED || flight.getStatus() == FlightStatus.DELAYED)
                && flight.getScheduledDepartureUtc().isAfter(LocalDateTime.now(ZoneOffset.UTC));
    }

    private static ApiDataResponse toResponse(Ticket ticket, ApiDataRequest data) {
        return new ApiDataResponse(ticket.getId(), data.documentType(), data.documentNumber(), data.issuingCountry(), data.nationalityCountry(),
                data.documentExpiryDate(), data.birthDate(), data.gender(), editable(ticket));
    }
}

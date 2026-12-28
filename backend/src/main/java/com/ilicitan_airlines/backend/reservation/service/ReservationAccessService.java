package com.ilicitan_airlines.backend.reservation.service;

import com.ilicitan_airlines.backend.global.enums.RateLimitScope;
import com.ilicitan_airlines.backend.global.service.RateLimitService;
import com.ilicitan_airlines.backend.reservation.dto.user.request.ReservationAccessRequest;
import com.ilicitan_airlines.backend.reservation.dto.user.response.ReservationAccessResponse;
import com.ilicitan_airlines.backend.reservation.entity.Reservation;
import com.ilicitan_airlines.backend.reservation.enums.ReservationStatus;
import com.ilicitan_airlines.backend.reservation.repository.ReservationPassengerRepository;
import com.ilicitan_airlines.backend.reservation.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.security.interfaces.RSAPublicKey;
import java.text.Normalizer;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class ReservationAccessService {
    private static final String PURPOSE = "reservation-access";
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern SPACES = Pattern.compile("[^\\p{L}\\p{N}]+");
    private final ReservationRepository reservationRepository;
    private final ReservationPassengerRepository passengerRepository;
    private final RateLimitService rateLimitService;
    private final JwtEncoder jwtEncoder;
    private final JwtDecoder reservationDecoder;
    private final String issuer;
    private final String audience;
    private final long expirationSeconds;

    public ReservationAccessService(ReservationRepository reservationRepository, ReservationPassengerRepository passengerRepository,
                                    RateLimitService rateLimitService, JwtEncoder jwtEncoder, RSAPublicKey publicKey,
                                    @Value("${auth.jwt.issuer}") String issuer, @Value("${auth.jwt.audience}") String audience,
                                    @Value("${reservation.access.expiration-seconds:7200}") long expirationSeconds) {
        this.reservationRepository = reservationRepository;
        this.passengerRepository = passengerRepository;
        this.rateLimitService = rateLimitService;
        this.jwtEncoder = jwtEncoder;
        this.issuer = issuer;
        this.audience = audience + ":reservation";
        this.expirationSeconds = expirationSeconds;
        if (expirationSeconds <= 0) throw new IllegalStateException("Caducidad de acceso inválida");
        var decoder = NimbusJwtDecoder.withPublicKey(publicKey).signatureAlgorithm(SignatureAlgorithm.RS256).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefaultWithIssuer(issuer),
                new JwtAudienceValidator(this.audience)));
        this.reservationDecoder = decoder;
    }

    @Transactional(readOnly = true)
    public ReservationAccessResponse open(ReservationAccessRequest request, String ip) {
        String reference = request.bookingReference().toUpperCase(Locale.ROOT);
        Duration window = Duration.ofMinutes(15);
        if (ip == null || ip.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dirección IP inválida");
        if (!rateLimitService.tryAcquireIndependent(RateLimitScope.RESERVATION_LOOKUP_IP, ip, 20, window)
                || !rateLimitService.tryAcquireIndependent(RateLimitScope.RESERVATION_LOOKUP_REFERENCE, reference, 5, window)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Demasiados intentos de acceso");
        }
        Reservation reservation = reservationRepository.findByBookingReference(reference)
                .filter(value -> value.getStatus() != ReservationStatus.PENDING)
                .orElseThrow(ReservationAccessService::unknownReservation);
        String[] parts = request.passengerName().split(",", -1);
        if (parts.length != 2 || normalize(parts[0]).isBlank() || normalize(parts[1]).isBlank()
                || passengerRepository.findAllByReservation_IdOrderByPassengerNumber(reservation.getId()).stream()
                .noneMatch(passenger -> normalize(passenger.getLastName()).equals(normalize(parts[0]))
                        && normalize(passenger.getFirstName()).equals(normalize(parts[1])))) {
            throw unknownReservation();
        }
        Instant now = Instant.now();
        Instant expires = now.plusSeconds(expirationSeconds);
        var claims = JwtClaimsSet.builder().issuer(issuer).audience(List.of(audience)).subject(reservation.getId().toString())
                .issuedAt(now).expiresAt(expires).id(UUID.randomUUID().toString()).claim("purpose", PURPOSE).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(SignatureAlgorithm.RS256).build(), claims)).getTokenValue();
        return new ReservationAccessResponse(reservation.getId(), token, expires);
    }

    public Reservation requireAccess(Long id, Jwt jwt, String token) {
        Reservation reservation = reservationRepository.findById(id).orElseThrow(ReservationAccessService::unknownReservation);
        authorize(reservation, jwt, token);
        return reservation;
    }

    public Reservation lockAccess(Long id, Jwt jwt, String token) {
        Reservation reservation = reservationRepository.findByIdForUpdate(id).orElseThrow(ReservationAccessService::unknownReservation);
        authorize(reservation, jwt, token);
        return reservation;
    }

    private void authorize(Reservation reservation, Jwt jwt, String token) {
        if (jwt != null && reservation.getUserAccount() != null
                && Objects.equals(reservation.getUserAccount().getId(), userId(jwt))) return;
        if (token != null && token.length() <= 4096 && reservation.getStatus() != ReservationStatus.PENDING) {
            try {
                Jwt access = reservationDecoder.decode(token);
                if (PURPOSE.equals(access.getClaimAsString("purpose")) && access.getExpiresAt() != null
                        && access.getExpiresAt().isAfter(Instant.now()) && reservation.getId().toString().equals(access.getSubject())) return;
            } catch (JwtException ignored) {
            }
        }
        throw unknownReservation();
    }

    public static Long userId(Jwt jwt) {
        if (jwt == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        try {
            return Long.valueOf(jwt.getSubject());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }

    private static String normalize(String value) {
        return SPACES.matcher(MARKS.matcher(Normalizer.normalize(value, Normalizer.Form.NFD)).replaceAll("")
                .toUpperCase(Locale.ROOT)).replaceAll(" ").trim();
    }

    private static ResponseStatusException unknownReservation() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "No se ha encontrado la reserva o los datos no coinciden");
    }
}

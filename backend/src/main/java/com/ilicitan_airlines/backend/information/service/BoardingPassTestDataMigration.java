package com.ilicitan_airlines.backend.information.service;

import com.ilicitan_airlines.backend.flight.repository.FlightRepository;
import com.ilicitan_airlines.backend.information.mapper.BcbpEncoder;
import com.ilicitan_airlines.backend.information.repository.BoardingPassRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.Comparator;

@Component
@RequiredArgsConstructor
public class BoardingPassTestDataMigration implements ApplicationRunner {
    private final BoardingPassRepository boardingPassRepository;
    private final FlightRepository flightRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        var legacy = boardingPassRepository.findAllByQrTokenStartingWithAndQrTokenEndingWith("ILBP-", "-TEST").stream()
                .sorted(Comparator.comparingLong(pass -> pass.getCheckin().getTicket().getReservationFlight().getFlight().getId()))
                .toList();
        Long previousFlightId = null;
        long sequence = 0;
        for (var pass : legacy) {
            var ticket = pass.getCheckin().getTicket();
            Long flightId = ticket.getReservationFlight().getFlight().getId();
            if (!flightId.equals(previousFlightId)) {
                flightRepository.findByIdForUpdate(flightId).orElseThrow();
                previousFlightId = flightId;
                sequence = boardingPassRepository.findMaxSequence(flightId);
            }
            pass.replaceLegacyTestCode(BcbpEncoder.encode(ticket, ++sequence));
        }
    }
}

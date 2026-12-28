package com.ilicitan_airlines.backend.flight.mapper;

import com.ilicitan_airlines.backend.flight.dto.user.response.CommercialFareOptionResponse;
import com.ilicitan_airlines.backend.flight.dto.user.response.FlightFareOptionResponse;
import com.ilicitan_airlines.backend.flight.entity.CommercialFare;
import com.ilicitan_airlines.backend.flight.repository.FlightFareRepository;
import java.math.BigDecimal;
import java.util.List;

public final class FlightFareMapper {
    private FlightFareMapper() {}

    public static FlightFareOptionResponse toResponse(FlightFareRepository.FareAvailability fare, int passengers,
                                                      List<CommercialFare> commercialFares, boolean aircraftStarlink) {
        var count = BigDecimal.valueOf(passengers);
        var options = commercialFares.stream().map(option -> {
            var price = option.priceFor(fare.getBasePrice());
            return new CommercialFareOptionResponse(option.getId(), option.getCode(), option.getSurcharge(), price,
                    price.multiply(count), option.getRefundable(), option.getChangeable(), aircraftStarlink && option.getStarlink(),
                    option.getFreeSeatSelection(), option.getFreeMeal());
        }).toList();
        return new FlightFareOptionResponse(fare.getId(), fare.getCabinClassCode(), fare.getCabinClassName(),
                fare.getAvailableSeats(), fare.getBasePrice(), fare.getBasePrice().multiply(count), fare.getBaggageAllowance(), options);
    }
}

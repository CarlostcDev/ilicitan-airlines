package com.carlostcdev.ilicitanairlines.ui.screens.booking

import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.model.BaggageAssignments
import com.carlostcdev.ilicitanairlines.model.BookingPassenger
import com.carlostcdev.ilicitanairlines.model.Flight
import com.carlostcdev.ilicitanairlines.model.SeatAssignments
import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import com.carlostcdev.ilicitanairlines.model.enums.PassengerType
import com.carlostcdev.ilicitanairlines.model.enums.TravelType
import com.carlostcdev.ilicitanairlines.util.rules.BookingRules
import java.time.LocalDate

data class BookingUiState(
    val originAirport: AirportResponse? = null,
    val destinationAirport: AirportResponse? = null,
    val outboundDate: LocalDate? = null,
    val inboundDate: LocalDate? = null,
    val travelType: TravelType = TravelType.ROUND_TRIP,
    val travelClass: CabinClassType = CabinClassType.ECONOMY,
    val adultPassengers: Int = BookingRules.MIN_ADULT_PASSENGERS,
    val minorPassengers: Int = BookingRules.MIN_MINOR_PASSENGERS,
    val outboundFlight: Flight? = null,
    val inboundFlight: Flight? = null,
    val baggages: BaggageAssignments = BaggageAssignments(),
    val seats: SeatAssignments = SeatAssignments(),
    val confirmedPassengers: List<BookingPassenger> = emptyList(),
) {
    operator fun get(flightType: FlightType): Flight? = when (flightType) {
        FlightType.OUTBOUND -> outboundFlight
        FlightType.INBOUND -> inboundFlight
    }

    val totalPassengers: Int get() = adultPassengers + minorPassengers
    val isRoundTrip: Boolean get() = travelType == TravelType.ROUND_TRIP
    val isOneWay: Boolean get() = travelType == TravelType.ONE_WAY
    val isItineraryCompleted: Boolean get() = originAirport != null && destinationAirport != null && outboundDate != null &&
            BookingRules.isValidPassengerCount(adultPassengers, minorPassengers) &&
            outboundFlight != null && baggages.isComplete(totalPassengers, isRoundTrip) &&
            seats.isComplete(totalPassengers, isRoundTrip) &&
            (!isRoundTrip || (inboundDate != null && inboundFlight != null))
    val arePassengersConfirmed: Boolean get() = totalPassengers > 0 && confirmedPassengers.size == totalPassengers
    val isBookingCompleted: Boolean get() = isItineraryCompleted && arePassengersConfirmed
    val travelEndDate: LocalDate? get() = listOfNotNull(outboundDate, inboundDate,
        outboundFlight?.option?.let { (it.estimatedArrivalTime ?: it.arrivalTime).toLocalDate() },
        inboundFlight?.option?.let { (it.estimatedArrivalTime ?: it.arrivalTime).toLocalDate() }
    ).maxOrNull()
    val passengerTypes: List<PassengerType> get() = List(adultPassengers) { PassengerType.ADULT } + List(minorPassengers) { PassengerType.MINOR }
}

package com.carlostcdev.ilicitanairlines.ui.screens.booking

import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.model.Baggage
import com.carlostcdev.ilicitanairlines.model.BookingPassenger
import com.carlostcdev.ilicitanairlines.model.Flight
import com.carlostcdev.ilicitanairlines.model.Seat
import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.model.enums.TravelType
import java.time.LocalDate

data class BookingUiState(
    val originAirport: AirportResponse? = null,
    val destinationAirport: AirportResponse? = null,
    val outboundDate: LocalDate? = null,
    val inboundDate: LocalDate? = null,
    val travelType: TravelType = TravelType.ROUND_TRIP,
    val travelClass: CabinClassType = CabinClassType.ECONOMY,
    val adultPassengers: Int = 1,
    val minorPassengers: Int = 0,
    val outboundFlight: Flight? = null,
    val inboundFlight: Flight? = null,
    val outboundBaggages: Set<Baggage> = emptySet(),
    val inboundBaggages: Set<Baggage> = emptySet(),
    val outboundSeat: Seat? = null,
    val inboundSeat: Seat? = null,
    val outboundRandomSeat: Boolean = false,
    val inboundRandomSeat: Boolean = false,
    val baggagesConfirmed: Boolean = false,
    val confirmedPassengers: List<BookingPassenger> = emptyList(),
) {
    val totalPassengers: Int get() = adultPassengers + minorPassengers
    val isRoundTrip: Boolean get() = travelType == TravelType.ROUND_TRIP
    val isOneWay: Boolean get() = travelType == TravelType.ONE_WAY
    val isBookingCompleted: Boolean get() = originAirport != null && destinationAirport != null && outboundDate != null && adultPassengers >= 1 && minorPassengers >= 0
            && totalPassengers in 1..8 && outboundFlight != null && baggagesConfirmed && outboundBaggages.any { it.included } && (outboundSeat != null || outboundRandomSeat) &&
            (!isRoundTrip || (inboundDate != null && inboundFlight != null && inboundBaggages.any { it.included } && (inboundSeat != null || inboundRandomSeat)))
    val arePassengersConfirmed: Boolean get() = totalPassengers > 0 && confirmedPassengers.size == totalPassengers
    val travelEndDate: LocalDate? get() = listOfNotNull(outboundDate, inboundDate,
            outboundFlight?.option?.let { (it.estimatedArrivalTime ?: it.arrivalTime).toLocalDate() },
            inboundFlight?.option?.let { (it.estimatedArrivalTime ?: it.arrivalTime).toLocalDate() }
        ).maxOrNull()
}
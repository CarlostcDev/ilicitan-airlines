package com.carlostcdev.ilicitanairlines.ui.screens.booking.flights

import com.carlostcdev.ilicitanairlines.model.Flight
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus

data class FlightsUiState(
    val flightsStatus: RequestStatus<FlightSearchResult> = RequestStatus.Idle
) {
    val outboundFlights: List<Flight> get() = flightsStatus.dataOrNull()?.outboundFlights.orEmpty()
    val returnFlights: List<Flight> get() = flightsStatus.dataOrNull()?.returnFlights.orEmpty()
}

data class FlightSearchResult(
    val outboundFlights: List<Flight>,
    val returnFlights: List<Flight>
)
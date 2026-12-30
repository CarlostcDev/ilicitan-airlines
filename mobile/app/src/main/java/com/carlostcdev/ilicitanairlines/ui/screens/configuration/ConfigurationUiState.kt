package com.carlostcdev.ilicitanairlines.ui.screens.configuration

import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.model.Configuration
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.dataOrEmpty

data class ConfigurationUiState(
    val configuration: Configuration = Configuration(),
    val airportsStatus: RequestStatus<List<AirportResponse>> = RequestStatus.Idle
) {
    val airports: List<AirportResponse> get() = airportsStatus.dataOrEmpty()
    val selectedAirport: AirportResponse? get() = airports.firstOrNull { it.iataCode == configuration.airportIata }
    val isLoading: Boolean get() = airportsStatus is RequestStatus.Loading
}
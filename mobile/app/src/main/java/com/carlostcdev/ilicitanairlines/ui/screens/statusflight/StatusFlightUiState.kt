package com.carlostcdev.ilicitanairlines.ui.screens.statusflight

import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightStatusResponse
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus

data class StatusFlightUiState(
    val flightStatus: RequestStatus<FlightStatusResponse> = RequestStatus.Idle
) {
    val flight: FlightStatusResponse? get() = flightStatus.dataOrNull()
}
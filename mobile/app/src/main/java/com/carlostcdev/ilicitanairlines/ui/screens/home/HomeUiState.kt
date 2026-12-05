package com.carlostcdev.ilicitanairlines.ui.screens.home

import androidx.annotation.StringRes
import com.carlostcdev.ilicitanairlines.model.Airport
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus
import java.time.LocalDate

data class HomeUiState(
    val origin: String = "",

    @param:StringRes
    val originError: Int? = null,

    val destination: String = "",

    @param:StringRes
    val destinationError: Int? = null,

    val departureDate: LocalDate? = null,

    @param:StringRes
    val departureError: Int? = null,

    val arrivalDate: LocalDate? = null,

    @param:StringRes
    val arrivalError: Int? = null,

    val departureAirportsStatus: RequestStatus<List<Airport>> = RequestStatus.Idle,
    val arrivalAirportsStatus: RequestStatus<List<Airport>> = RequestStatus.Idle,
    val selectedOrigin: Airport? = null,
    val selectedDestination: Airport? = null
)
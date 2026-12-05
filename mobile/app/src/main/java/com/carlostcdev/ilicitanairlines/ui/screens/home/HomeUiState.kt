package com.carlostcdev.ilicitanairlines.ui.screens.home

import androidx.annotation.StringRes
import com.carlostcdev.ilicitanairlines.model.Airport
import java.time.LocalDate

data class HomeUiState(
    val origin: String = "",
    @param:StringRes val originError: Int? = null,
    val destination: String = "",
    @param:StringRes val destinationError: Int? = null,
    val departureDate: LocalDate? = null,
    @param:StringRes val departureError: Int? = null,
    val arrivalDate: LocalDate? = null,
    @param:StringRes val arrivalError: Int? = null,
    val returnMode: Boolean = true,
    val departureAirportsStatus: AirportRequestStatus = AirportRequestStatus.Idle,
    val arrivalAirportsStatus: AirportRequestStatus = AirportRequestStatus.Idle,
    val selectedOrigin: Airport? = null,
    val selectedDestination: Airport? = null
)
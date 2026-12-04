package com.carlostcdev.ilicitanairlines.ui.screens.home

import com.carlostcdev.ilicitanairlines.model.Airport

sealed interface AirportRequestStatus {
    data object Idle : AirportRequestStatus
    data object Loading : AirportRequestStatus
    data object Error : AirportRequestStatus
    data class Success(val airports: List<Airport>) : AirportRequestStatus
}
package com.carlostcdev.ilicitanairlines.ui.screens.booking.travelresume

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingViewModel
import com.carlostcdev.ilicitanairlines.ui.sections.ResumeCard

@Composable
fun TravelResumeScreen(
    bookingViewModel: BookingViewModel,
    onConfirm: () -> Unit
) {
    val booking by bookingViewModel.uiState.collectAsStateWithLifecycle()

    Column(

    ) {
        ResumeCard(
            icon = TODO(),
            aircraftModel = booking.outboundFlight.aircraftModel,
            iataCode = TODO(),
            originCode = TODO(),
            originCity = TODO(),
            destinationCode = TODO(),
            destinationCity = TODO(),
            duration = TODO(),
            departureDate = TODO(),
            departureTime = TODO(),
            arrivalDate = TODO(),
            arrivalTime = TODO(),
            baggages = TODO(),
            seat = TODO(),
            modifier = TODO()
        )
    }
}
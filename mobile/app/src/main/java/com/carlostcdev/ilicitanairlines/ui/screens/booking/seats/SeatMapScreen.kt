package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.CabinClassResponse
import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatResponse
import com.carlostcdev.ilicitanairlines.ui.components.CabinClassCard
import com.carlostcdev.ilicitanairlines.ui.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.ui.enums.FlightType
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingViewModel
import com.carlostcdev.ilicitanairlines.ui.sections.SeatMapCard
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing

@Composable
fun SeatMapScreen(
    bookingViewModel: BookingViewModel,
    flightType: FlightType,
    onConfirm: (SeatResponse) -> Unit,
    seatsViewModel: SeatsViewModel,
    modifier: Modifier = Modifier
) {
    val booking by bookingViewModel.uiState.collectAsStateWithLifecycle()
    val state by seatsViewModel.uiState.collectAsStateWithLifecycle()

    Column(
        
    ) {
        CabinClassCard(
            cabinClass = CabinClassResponse("Economy", CabinClassType.ECONOMY, 24.99),
            color = state.getColor(booking.travelClass),
            modifier = Modifier.padding(AppSpacing.p12)
        )
        SeatMapCard(
            seats = listOf(),
            minRow = 6,
            maxRow = 40,
            maxColumn = 'F',
            selectedSeat = null,
            onSelectSeat = onConfirm
        )
    }
}
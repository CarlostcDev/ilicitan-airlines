package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.carlostcdev.ilicitanairlines.ui.components.CabinClassCard
import com.carlostcdev.ilicitanairlines.ui.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.ui.sections.SeatMapCard

@Composable
fun SeatMapScreen(
    seatsViewModel: SeatsViewModel = viewModel()
) {
    Column(
        
    ) {
        CabinClassCard(
            classes = listOf(),
            colorMapper = { cabinClass ->
                when (cabinClass) {
                    CabinClassType.ECONOMY -> Color.Green
                    CabinClassType.PREMIUM -> Color.Blue
                    CabinClassType.BUSINESS -> Color.Magenta
                    CabinClassType.FIRST -> Color.Yellow
                }
            }
        )
        SeatMapCard(
            seats = listOf(),
            minRow = 6,
            maxRow = 40,
            maxColumn = 'F',
            selectedSeat = null,
            onSelectSeat = {}
        )
    }
}
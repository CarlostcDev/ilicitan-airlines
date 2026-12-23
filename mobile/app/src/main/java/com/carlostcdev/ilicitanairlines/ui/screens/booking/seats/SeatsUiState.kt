package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats

import androidx.compose.ui.graphics.Color
import com.carlostcdev.ilicitanairlines.model.SeatAssignments
import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

data class SeatsUiState(
    val seats: SeatAssignments = SeatAssignments()
) {
    fun isAllSelected(totalPassengers: Int, isRoundTrip: Boolean): Boolean = seats.isComplete(totalPassengers, isRoundTrip)
    fun getColor(cabinClassType: CabinClassType): Color = when(cabinClassType) {
        CabinClassType.ECONOMY -> Palette.primary
        CabinClassType.PREMIUM -> Palette.yellow
        CabinClassType.BUSINESS -> Palette.orange
        CabinClassType.FIRST -> Palette.warn
    }
}
package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats

import androidx.compose.ui.graphics.Color
import com.carlostcdev.ilicitanairlines.model.Seat
import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

data class SeatsUiState(
    val selectedSeatOutbound: Seat? = null,
    val selectedRandomOutbound: Boolean = false,
    val selectedSeatInbound: Seat? = null,
    val selectedRandomInbound: Boolean = false
) {
    fun isAllSelected(isRoundTrip: Boolean): Boolean = (selectedSeatOutbound != null || selectedRandomOutbound) && (!isRoundTrip || selectedSeatInbound != null || selectedRandomInbound)
    fun getColor(cabinClassType: CabinClassType): Color = when(cabinClassType) {
        CabinClassType.ECONOMY -> Palette.primary
        CabinClassType.PREMIUM -> Palette.yellow
        CabinClassType.BUSINESS -> Palette.orange
        CabinClassType.FIRST -> Palette.warn
    }
}
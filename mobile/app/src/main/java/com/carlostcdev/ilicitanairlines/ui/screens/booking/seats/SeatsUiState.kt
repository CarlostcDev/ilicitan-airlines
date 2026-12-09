package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats

import com.carlostcdev.ilicitanairlines.model.Seat

data class SeatsUiState(
    val selectedSeatOutbound: Seat? = null,
    val selectedRandomOutbound: Boolean = false,
    val selectedSeatInbound: Seat? = null,
    val selectedRandomInbound: Boolean = false
) {
    fun isAllSelected(isRoundTrip: Boolean): Boolean = (selectedSeatOutbound != null || selectedRandomOutbound) && (!isRoundTrip || selectedSeatInbound != null || selectedRandomInbound)
}
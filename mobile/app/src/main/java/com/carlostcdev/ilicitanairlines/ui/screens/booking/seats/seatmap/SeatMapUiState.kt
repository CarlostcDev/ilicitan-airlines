package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats.seatmap

import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatMapResponse
import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatResponse
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus

data class SeatMapUiState(
    val seatMapStatus: RequestStatus<SeatMapResponse> = RequestStatus.Idle,
    val selectedSeat: SeatResponse? = null
)
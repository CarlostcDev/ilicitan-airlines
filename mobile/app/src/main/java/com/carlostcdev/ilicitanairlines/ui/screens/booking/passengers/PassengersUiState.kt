package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers

import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerResponse
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus
import com.carlostcdev.ilicitanairlines.ui.state.dataOrEmpty

data class PassengersUiState(
    val savedPassengersStatus: RequestStatus<List<UserPassengerResponse>> = RequestStatus.Idle,
    val forms: List<PassengerFormState> = emptyList()
) {
    val savedPassengers: List<UserPassengerResponse> get() = savedPassengersStatus.dataOrEmpty()
}
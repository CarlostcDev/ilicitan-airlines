package com.carlostcdev.ilicitanairlines.ui.screens.profile

import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerDocumentResponse
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserPassengerResponse
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.dataOrEmpty

data class ProfileUiState(
    val passengersStatus: RequestStatus<List<UserPassengerResponse>> = RequestStatus.Idle,
    val documentsStatus: RequestStatus<List<UserPassengerDocumentResponse>> = RequestStatus.Idle,
    val isLoading: Boolean = false
) {
    val passengers get() = passengersStatus.dataOrEmpty()
    val documents get() = documentsStatus.dataOrEmpty()
}
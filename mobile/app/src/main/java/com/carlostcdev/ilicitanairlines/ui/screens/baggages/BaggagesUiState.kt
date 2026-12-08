package com.carlostcdev.ilicitanairlines.ui.screens.baggages

import com.carlostcdev.ilicitanairlines.data.remote.baggage.dto.response.BaggageOptionResponse
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus

data class BaggagesUiState(
    val baggageOptionsStatus: RequestStatus<List<BaggageOptionResponse>> = RequestStatus.Idle,
    val selectedOutboundBaggageIds: Set<Long> = emptySet(),
    val selectedReturnBaggageIds: Set<Long> = emptySet()
)
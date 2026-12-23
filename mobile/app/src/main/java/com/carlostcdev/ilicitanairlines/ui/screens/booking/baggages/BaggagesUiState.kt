package com.carlostcdev.ilicitanairlines.ui.screens.booking.baggages

import com.carlostcdev.ilicitanairlines.model.Baggage
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.dataOrEmpty

data class BaggagesUiState(
    val baggageOptionsStatus: RequestStatus<List<Baggage>> = RequestStatus.Idle,
    val selectedOutboundBaggageIds: Set<Long> = emptySet(),
    val selectedReturnBaggageIds: Set<Long> = emptySet()
) {
    val baggages: List<Baggage> get() = baggageOptionsStatus.dataOrEmpty()
    val includedIds: Set<Long> get() = baggages.filter { it.included }.map { it.id }.toSet()
    val selectedOutboundBaggages: Set<Baggage> get() = baggages.filter { it.included || it.id in selectedOutboundBaggageIds }.toSet()
    val selectedReturnBaggages: Set<Baggage> get() = baggages.filter { it.included || it.id in selectedReturnBaggageIds }.toSet()
    val hasSelectedExtras: Boolean get() = selectedOutboundBaggageIds.any { it !in includedIds } || selectedReturnBaggageIds.any { it !in includedIds }
}
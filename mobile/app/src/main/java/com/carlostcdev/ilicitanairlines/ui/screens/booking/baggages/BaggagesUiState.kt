package com.carlostcdev.ilicitanairlines.ui.screens.booking.baggages

import com.carlostcdev.ilicitanairlines.model.Baggage
import com.carlostcdev.ilicitanairlines.model.BaggageAssignments
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.dataOrEmpty

data class BaggagesUiState(
    val baggageOptionsStatus: RequestStatus<List<Baggage>> = RequestStatus.Idle,
    val selectedOutboundBaggageIds: Map<Int, Set<Long>> = emptyMap(),
    val selectedReturnBaggageIds: Map<Int, Set<Long>> = emptyMap()
) {
    val baggages: List<Baggage> get() = baggageOptionsStatus.dataOrEmpty()
    val includedIds: Set<Long> get() = baggages.filter { it.included || it.price == 0.0 }.map { it.id }.toSet()
    val hasSelectedExtras: Boolean get() = selectedOutboundBaggageIds.values.any { ids -> ids.any { it !in includedIds } } ||
            selectedReturnBaggageIds.values.any { ids -> ids.any { it !in includedIds } }

    fun toAssignments(totalPassengers: Int, isRoundTrip: Boolean): BaggageAssignments {
        val included = includedIds
        fun createAssignments(selectedIds: Map<Int, Set<Long>>): Map<Int, Set<Baggage>> {
            return (1..totalPassengers).associateWith { passengerNumber ->
                baggages.filter {
                    it.id in included || it.id in selectedIds[passengerNumber].orEmpty()
                }.toSet()
            }
        }

        return BaggageAssignments(
            outbound = createAssignments(selectedOutboundBaggageIds),
            inbound = if (isRoundTrip) createAssignments(selectedReturnBaggageIds) else emptyMap()
        )
    }
}
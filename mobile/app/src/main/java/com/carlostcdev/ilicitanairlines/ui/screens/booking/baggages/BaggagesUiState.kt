package com.carlostcdev.ilicitanairlines.ui.screens.booking.baggages

import com.carlostcdev.ilicitanairlines.model.Baggage
import com.carlostcdev.ilicitanairlines.model.BaggageAssignments
import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingUiState
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.dataOrEmpty

internal val BookingUiState.directBaggageSelection: Boolean get() = isOneWay && totalPassengers == 1

data class BaggagesUiState(
    val baggageOptionsStatus: RequestStatus<List<Baggage>> = RequestStatus.Idle,
    val selections: Map<Long, BaggageSelection> = emptyMap(),
    val draft: BaggageSelection? = null
) {
    val baggages: List<Baggage> get() = baggageOptionsStatus.dataOrEmpty()
    val total = selections.values.sumOf { it.subtotal }

    fun restoreSelection(booking: BookingUiState): BaggagesUiState {
        val passengers = 1..booking.totalPassengers
        val restored = buildMap<Long, BaggageSelection> {
            for (baggage in baggages) {
                if (baggage.isIncluded) continue
                fun selected(flightType: FlightType) = passengers.filterTo(linkedSetOf()) { number ->
                    booking.baggages[flightType][number].orEmpty().any { it.id == baggage.id }
                }

                val selection = BaggageSelection(
                    baggage = baggage,
                    outbound = selected(FlightType.OUTBOUND),
                    inbound = if (booking.isRoundTrip) selected(FlightType.INBOUND) else emptySet()
                )
                if (selection.count > 0) put(baggage.id, selection)
            }
        }
        return copy(selections = restored, draft = null)
    }

    fun select(baggage: Baggage, directSelection: Boolean): BaggagesUiState {
        if (baggage.isIncluded) return this
        val selection = selections[baggage.id] ?: BaggageSelection(baggage)
        return if (directSelection) withSelection(selection.toggle(FlightType.OUTBOUND, setOf(1)))
        else copy(draft = selection)
    }

    fun withSelection(selection: BaggageSelection): BaggagesUiState {
        if (selection.baggage.isIncluded) return this
        val id = selection.baggage.id
        val updated = if (selection.count == 0) selections - id else selections + (id to selection)
        return copy(selections = updated)
    }

    fun toAssignments(totalPassengers: Int, isRoundTrip: Boolean): BaggageAssignments {
        fun assignments(flightType: FlightType) = (1..totalPassengers).associateWith { number ->
            baggages.filterTo(linkedSetOf()) { baggage ->
                baggage.isIncluded || selections[baggage.id]?.get(flightType)?.contains(number) == true
            }
        }

        return BaggageAssignments(
            outbound = assignments(FlightType.OUTBOUND),
            inbound = if (isRoundTrip) assignments(FlightType.INBOUND) else emptyMap()
        )
    }
}

data class BaggageSelection(
    val baggage: Baggage,
    val outbound: Set<Int> = emptySet(),
    val inbound: Set<Int> = emptySet()
) {
    val count: Int get() = outbound.size + inbound.size
    val subtotal = baggage.price.toBigDecimal() * count.toBigDecimal()

    operator fun get(flightType: FlightType): Set<Int> = when (flightType) {
        FlightType.OUTBOUND -> outbound
        FlightType.INBOUND -> inbound
    }

    fun toggle(flightType: FlightType, passengers: Set<Int>): BaggageSelection {
        val selected = this[flightType]
        val updated = if (selected.containsAll(passengers)) selected - passengers else selected + passengers
        return when (flightType) {
            FlightType.OUTBOUND -> copy(outbound = updated)
            FlightType.INBOUND -> copy(inbound = updated)
        }
    }
}

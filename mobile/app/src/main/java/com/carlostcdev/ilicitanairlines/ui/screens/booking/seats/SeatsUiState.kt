package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats

import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatMapResponse
import com.carlostcdev.ilicitanairlines.model.SeatAssignments
import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import java.math.BigDecimal

data class SeatsUiState(
    val totalPassengers: Int = 0,
    val isRoundTrip: Boolean = false,
    val activePassengers: Map<FlightType, Int> = emptyMap(),
    val seats: SeatAssignments = SeatAssignments(),
    val seatMaps: Map<FlightType, RequestStatus<SeatMapResponse>> = emptyMap(),
    val changedFlights: Set<FlightType> = emptySet()
) {
    fun passengerNumber(flightType: FlightType): Int = activePassengers[flightType] ?: 1

    fun seatMapStatus(flightType: FlightType): RequestStatus<SeatMapResponse> = seatMaps[flightType] ?: RequestStatus.Idle

    fun hasNextFlight(flightType: FlightType): Boolean = isRoundTrip && flightType == FlightType.OUTBOUND

    fun seatOwners(flightType: FlightType): Map<Long, Int> = seats[flightType].mapNotNull { (number, seat) ->
        seat?.let { it.flightSeatId to number }
    }.toMap()

    val totalPrice: BigDecimal get() = (seats.outbound.values + seats.inbound.values)
        .filterNotNull().sumOf { BigDecimal.valueOf(it.price) }

    fun canContinue(flightType: FlightType): Boolean = seats.isComplete(totalPassengers, isRoundTrip) &&
            isReady(flightType) && (hasNextFlight(flightType) || !isRoundTrip || isReady(FlightType.OUTBOUND))

    private fun isReady(flightType: FlightType): Boolean =
        seats[flightType].values.all { it == null } || seatMapStatus(flightType) is RequestStatus.Success
}

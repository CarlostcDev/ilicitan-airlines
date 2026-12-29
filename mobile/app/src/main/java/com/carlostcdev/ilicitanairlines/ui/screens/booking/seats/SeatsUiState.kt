package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats

import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatMapResponse
import com.carlostcdev.ilicitanairlines.model.SeatAssignments
import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import java.math.BigDecimal

data class SeatsUiState(
    val totalPassengers: Int = 0,
    val isRoundTrip: Boolean = false,
    val flightType: FlightType = FlightType.OUTBOUND,
    val activePassengers: Map<FlightType, Int> = emptyMap(),
    val seats: SeatAssignments = SeatAssignments(),
    val seatMaps: Map<FlightType, RequestStatus<SeatMapResponse>> = emptyMap(),
    val changedFlights: Set<FlightType> = emptySet()
) {
    val passengerNumber: Int get() = activePassengers[flightType] ?: 1
    val currentSeats get() = seats[flightType]
    val selectedSeat get() = currentSeats[passengerNumber]
    val seatMapStatus get() = seatMaps[flightType] ?: RequestStatus.Idle
    val hasNextFlight: Boolean get() = isRoundTrip && flightType == FlightType.OUTBOUND
    val seatOwners: Map<Long, Int> get() = currentSeats.mapNotNull { (number, seat) ->
        seat?.let { it.flightSeatId to number }
    }.toMap()
    val totalPrice: BigDecimal get() = (seats.outbound.values + seats.inbound.values)
        .filterNotNull().sumOf { BigDecimal.valueOf(it.price) }

    val canContinue: Boolean get() = seats.isComplete(totalPassengers, isRoundTrip) &&
            isReady(flightType) && (hasNextFlight || !isRoundTrip || isReady(FlightType.OUTBOUND))

    private fun isReady(flight: FlightType): Boolean =
        seats[flight].values.all { it == null } || seatMaps[flight] is RequestStatus.Success
}

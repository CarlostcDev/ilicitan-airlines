package com.carlostcdev.ilicitanairlines.model

import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import com.carlostcdev.ilicitanairlines.util.rules.BookingRules

data class SeatAssignments(
    val outbound: Map<Int, Seat?> = emptyMap(),
    val inbound: Map<Int, Seat?> = emptyMap()
) {
    operator fun get(flightType: FlightType): Map<Int, Seat?> = when (flightType) {
        FlightType.OUTBOUND -> outbound
        FlightType.INBOUND -> inbound
    }

    fun select(flightType: FlightType, passengerNumber: Int, seat: Seat?): SeatAssignments {
        val seats = this[flightType]
        if (seat != null && seats.any { [number, selected] -> number != passengerNumber && selected?.flightSeatId == seat.flightSeatId }) return this
        return when (flightType) {
            FlightType.OUTBOUND -> copy(outbound = outbound + (passengerNumber to seat))
            FlightType.INBOUND -> copy(inbound = inbound + (passengerNumber to seat))
        }
    }

    fun remove(flightType: FlightType, passengerNumber: Int): SeatAssignments = when (flightType) {
        FlightType.OUTBOUND -> copy(outbound = outbound - passengerNumber)
        FlightType.INBOUND -> copy(inbound = inbound - passengerNumber)
    }

    fun isComplete(totalPassengers: Int, isRoundTrip: Boolean): Boolean {
        if (totalPassengers !in BookingRules.MIN_PASSENGERS..BookingRules.MAX_PASSENGERS) return false
        val expected = (1..totalPassengers).toSet()
        fun isValid(seats: Map<Int, Seat?>): Boolean {
            val ids = seats.values.filterNotNull().map { it.flightSeatId }
            return seats.keys == expected && ids.size == ids.distinct().size
        }
        return isValid(outbound) && if (isRoundTrip) isValid(inbound) else inbound.isEmpty()
    }
}
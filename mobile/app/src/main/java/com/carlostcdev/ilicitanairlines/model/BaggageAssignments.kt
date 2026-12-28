package com.carlostcdev.ilicitanairlines.model

import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import com.carlostcdev.ilicitanairlines.util.rules.BookingRules

data class BaggageAssignments(
    val outbound: Map<Int, Set<Baggage>> = emptyMap(),
    val inbound: Map<Int, Set<Baggage>> = emptyMap()
) {
    operator fun get(flightType: FlightType): Map<Int, Set<Baggage>> = when (flightType) {
        FlightType.OUTBOUND -> outbound
        FlightType.INBOUND -> inbound
    }

    fun isComplete(totalPassengers: Int, isRoundTrip: Boolean): Boolean {
        if (totalPassengers !in BookingRules.MIN_PASSENGERS..BookingRules.MAX_PASSENGERS) return false
        val expected = (1..totalPassengers).toSet()

        fun isValid(baggages: Map<Int, Set<Baggage>>): Boolean {
            return baggages.keys == expected && baggages.values.all { selected ->
                selected.any { it.included || it.price == 0.0 }
            }
        }

        return isValid(outbound) && if (isRoundTrip) isValid(inbound) else inbound.isEmpty()
    }
}
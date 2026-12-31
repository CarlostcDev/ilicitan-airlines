package com.carlostcdev.ilicitanairlines.util.rules

object BookingRules {
    const val MIN_ADULT_PASSENGERS = 1
    const val MIN_MINOR_PASSENGERS = 0
    const val MIN_PASSENGERS = 1
    const val MAX_PASSENGERS = 8
    const val MAX_BOOKING_MONTHS = 12
    const val MIN_ADULT_AGE = 13

    fun isValidPassengerCount(adults: Int, minors: Int): Boolean = adults in MIN_ADULT_PASSENGERS..MAX_PASSENGERS && minors in MIN_MINOR_PASSENGERS..(MAX_PASSENGERS - adults)
}
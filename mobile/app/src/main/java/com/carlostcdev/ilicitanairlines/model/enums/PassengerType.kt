package com.carlostcdev.ilicitanairlines.model.enums

import com.carlostcdev.ilicitanairlines.util.rules.BookingRules
import java.time.LocalDate
import java.time.Period

enum class PassengerType {
    ADULT,
    MINOR;

    fun matchesAge(birthDate: LocalDate, travelDate: LocalDate): Boolean {
        if (birthDate.isAfter(travelDate)) return false
        val age = Period.between(birthDate, travelDate).years
        return when (this) {
            ADULT -> age >= BookingRules.MIN_ADULT_AGE
            MINOR -> age < BookingRules.MIN_ADULT_AGE
        }
    }
}
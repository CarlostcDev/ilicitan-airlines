package com.carlostcdev.ilicitanairlines.model.enums

import java.time.LocalDate
import java.time.Period

enum class PassengerType {
    ADULT,
    MINOR;

    companion object {
        const val MIN_ADULT_AGE = 13
    }

    fun matchesAge(birthDate: LocalDate, travelDate: LocalDate): Boolean {
        if (birthDate.isAfter(travelDate)) return false
        val age = Period.between(birthDate, travelDate).years

        return when (this) {
            ADULT -> age >= MIN_ADULT_AGE
            MINOR -> age < MIN_ADULT_AGE
        }
    }
}
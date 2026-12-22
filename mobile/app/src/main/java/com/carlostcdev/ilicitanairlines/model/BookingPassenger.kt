package com.carlostcdev.ilicitanairlines.model

import java.time.LocalDate

data class BookingPassenger(
    val passengerNumber: Int,
    val firstName: String,
    val lastName: String,
    val birthDate: LocalDate,
    val gender: String,
    val nationalityCountry: String,
    val documentType: String,
    val documentNumber: String,
    val issuingCountry: String,
    val documentExpiryDate: LocalDate
)
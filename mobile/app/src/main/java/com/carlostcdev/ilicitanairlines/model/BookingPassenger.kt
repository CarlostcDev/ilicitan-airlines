package com.carlostcdev.ilicitanairlines.model

import com.carlostcdev.ilicitanairlines.model.enums.DocumentType
import com.carlostcdev.ilicitanairlines.model.enums.Gender
import java.time.LocalDate

data class BookingPassenger(
    val passengerNumber: Int,
    val firstName: String,
    val lastName: String,
    val birthDate: LocalDate,
    val gender: Gender,
    val nationalityCountry: String,
    val documentType: DocumentType,
    val documentNumber: String,
    val issuingCountry: String,
    val documentExpiryDate: LocalDate,
    val email: String? = null
)
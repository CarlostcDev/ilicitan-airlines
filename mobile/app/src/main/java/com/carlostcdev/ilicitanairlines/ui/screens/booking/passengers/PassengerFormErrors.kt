package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers

import androidx.annotation.StringRes

data class PassengerFormErrors(
    @param:StringRes val firstName: Int? = null,
    @param:StringRes val lastName: Int? = null,
    @param:StringRes val birthDate: Int? = null,
    @param:StringRes val gender: Int? = null,
    @param:StringRes val nationalityCountry: Int? = null,
    @param:StringRes val documentType: Int? = null,
    @param:StringRes val documentNumber: Int? = null,
    @param:StringRes val issuingCountry: Int? = null,
    @param:StringRes val documentExpiryDate: Int? = null
) {
    val isValid: Boolean
        get() = listOf(
            firstName, lastName, birthDate, gender, nationalityCountry,
            documentType, documentNumber, issuingCountry, documentExpiryDate
        ).all { it == null }
}
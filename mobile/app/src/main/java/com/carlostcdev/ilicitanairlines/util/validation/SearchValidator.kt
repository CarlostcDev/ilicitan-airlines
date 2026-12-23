package com.carlostcdev.ilicitanairlines.util.validation

import androidx.annotation.StringRes
import com.carlostcdev.ilicitanairlines.R
import java.time.LocalDate

object SearchValidator {
    @StringRes
    fun validateOrigin(originId: Long?): Int? =
        if (originId == null) R.string.input_error_empty else null

    @StringRes
    fun validateDestination(originId: Long?, destinationId: Long?, required: Boolean): Int? = when {
        !required -> null
        destinationId == null -> R.string.input_error_empty
        destinationId == originId -> R.string.input_error_same
        else -> null
    }

    @StringRes
    fun validateDepartureDate(departureDate: LocalDate?, today: LocalDate = LocalDate.now()): Int? = when {
        departureDate == null -> R.string.input_error_empty
        departureDate.isBefore(today) -> R.string.error_departure_date_invalid
        else -> null
    }

    @StringRes
    fun validateArrivalDate(departureDate: LocalDate?, arrivalDate: LocalDate?, isRoundTrip: Boolean): Int? = when {
        !isRoundTrip -> null
        arrivalDate == null -> R.string.input_error_empty
        departureDate != null && arrivalDate.isBefore(departureDate) -> R.string.input_error_future_date
        else -> null
    }
}
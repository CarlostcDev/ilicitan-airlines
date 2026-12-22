package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers

import androidx.compose.foundation.text.input.TextFieldState
import java.time.LocalDate

data class PassengerFormState(
    val savedPassengerId: Long? = null,
    val firstName: TextFieldState = TextFieldState(),
    val lastName: TextFieldState = TextFieldState(),
    val birthDate: LocalDate? = null,
    val gender: String = "UNSPECIFIED",
    val nationalityCountry: String? = null
)
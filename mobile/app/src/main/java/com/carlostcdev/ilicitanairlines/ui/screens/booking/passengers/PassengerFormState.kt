package com.carlostcdev.ilicitanairlines.ui.screens.booking.passengers

import androidx.compose.foundation.text.input.TextFieldState

data class PassengerFormState(
    val savedPassengerId: Long? = null,
    val firstName: TextFieldState = TextFieldState(),
    val lastName: TextFieldState = TextFieldState(),
    val birthDate: TextFieldState = TextFieldState(),
    val gender: String = "UNSPECIFIED",
    val nationalityCountry: TextFieldState = TextFieldState()
)
package com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.request

import com.carlostcdev.ilicitanairlines.model.enums.Gender
import kotlinx.serialization.Serializable

@Serializable
data class UserPassengerRequest(
    val firstName: String,
    val lastName: String,
    val birthDate: String? = null,
    val gender: Gender = Gender.UNSPECIFIED,
    val nationalityCountry: String? = null,
    val self: Boolean = false
)
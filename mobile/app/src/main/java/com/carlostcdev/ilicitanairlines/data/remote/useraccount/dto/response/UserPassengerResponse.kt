package com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response

import com.carlostcdev.ilicitanairlines.model.enums.Gender
import kotlinx.serialization.Serializable

@Serializable
data class UserPassengerResponse(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val birthDate: String? = null,
    val gender: Gender,
    val nationalityCountry: String? = null,
    val self: Boolean
)
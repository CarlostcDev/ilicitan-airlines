package com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.request

import kotlinx.serialization.Serializable

@Serializable
data class UserPassengerRequest(
    val firstName: String,
    val lastName: String,
    val birthDate: String? = null,
    val gender: String = "UNSPECIFIED",
    val nationalityCountry: String? = null,
    val self: Boolean = false
)
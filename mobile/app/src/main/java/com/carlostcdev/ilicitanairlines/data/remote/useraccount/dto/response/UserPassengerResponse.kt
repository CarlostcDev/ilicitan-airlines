package com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class UserPassengerResponse(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val birthDate: String? = null,
    val gender: String,
    val nationalityCountry: String? = null,
    val self: Boolean
)
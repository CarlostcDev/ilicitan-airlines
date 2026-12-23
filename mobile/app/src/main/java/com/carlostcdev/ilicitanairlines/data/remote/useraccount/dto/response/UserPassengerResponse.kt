package com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response

import com.carlostcdev.ilicitanairlines.model.enums.Gender
import com.carlostcdev.ilicitanairlines.util.serializers.LocalDateSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data class UserPassengerResponse(
    val id: Long,
    val firstName: String,
    val lastName: String,
    @Serializable(with = LocalDateSerializer::class)
    val birthDate: LocalDate? = null,
    val gender: Gender,
    val nationalityCountry: String? = null,
    val self: Boolean
)
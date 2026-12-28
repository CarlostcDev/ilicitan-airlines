package com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request

import com.carlostcdev.ilicitanairlines.model.enums.DocumentType
import com.carlostcdev.ilicitanairlines.model.enums.Gender
import com.carlostcdev.ilicitanairlines.util.serializers.LocalDateSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data class ApiDataRequest(
    val documentType: DocumentType,
    val documentNumber: String,
    val issuingCountry: String,
    val nationalityCountry: String,
    @Serializable(with = LocalDateSerializer::class)
    val documentExpiryDate: LocalDate,
    @Serializable(with = LocalDateSerializer::class)
    val birthDate: LocalDate,
    val gender: Gender
)

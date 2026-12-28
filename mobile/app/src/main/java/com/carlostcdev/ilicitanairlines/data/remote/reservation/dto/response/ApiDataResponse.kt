package com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response

import com.carlostcdev.ilicitanairlines.model.enums.DocumentType
import com.carlostcdev.ilicitanairlines.model.enums.Gender
import com.carlostcdev.ilicitanairlines.util.serializers.LocalDateSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data class ApiDataResponse(
    val ticketId: Long,
    val documentType: DocumentType? = null,
    val documentNumber: String? = null,
    val issuingCountry: String? = null,
    val nationalityCountry: String? = null,
    @Serializable(with = LocalDateSerializer::class)
    val documentExpiryDate: LocalDate? = null,
    @Serializable(with = LocalDateSerializer::class)
    val birthDate: LocalDate? = null,
    val gender: Gender? = null,
    val editable: Boolean
)

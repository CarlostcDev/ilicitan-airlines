package com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response

import com.carlostcdev.ilicitanairlines.util.serializers.OffsetDateTimeSerializer
import kotlinx.serialization.Serializable
import java.time.OffsetDateTime

@Serializable
data class CheckinResponse(
    val reservationFlightId: Long,
    @Serializable(with = OffsetDateTimeSerializer::class)
    val opensAtUtc: OffsetDateTime,
    @Serializable(with = OffsetDateTimeSerializer::class)
    val closesAtUtc: OffsetDateTime,
    val available: Boolean,
    val completed: Boolean,
    val boardingPasses: List<BoardingPassResponse>
)

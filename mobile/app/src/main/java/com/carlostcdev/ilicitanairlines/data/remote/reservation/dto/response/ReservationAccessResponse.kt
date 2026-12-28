package com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response

import com.carlostcdev.ilicitanairlines.util.serializers.InstantSerializer
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
data class ReservationAccessResponse(
    val reservationId: Long,
    val accessToken: String,
    @Serializable(with = InstantSerializer::class)
    val expiresAt: Instant
)

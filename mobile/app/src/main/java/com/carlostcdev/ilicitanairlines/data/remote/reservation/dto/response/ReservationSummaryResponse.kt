package com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response

import com.carlostcdev.ilicitanairlines.model.enums.ReservationStatus
import com.carlostcdev.ilicitanairlines.util.serializers.BigDecimalSerializer
import com.carlostcdev.ilicitanairlines.util.serializers.OffsetDateTimeSerializer
import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.time.OffsetDateTime

@Serializable
data class ReservationSummaryResponse(
    val id: Long,
    val bookingReference: String,
    val status: ReservationStatus,
    @Serializable(with = BigDecimalSerializer::class)
    val totalAmount: BigDecimal,
    @Serializable(with = OffsetDateTimeSerializer::class)
    val createdAtUtc: OffsetDateTime,
    val flights: List<ReservationFlightResponse>
)

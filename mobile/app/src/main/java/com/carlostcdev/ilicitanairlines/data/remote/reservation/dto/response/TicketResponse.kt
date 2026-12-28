package com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response

import com.carlostcdev.ilicitanairlines.model.enums.TicketStatus
import com.carlostcdev.ilicitanairlines.util.serializers.BigDecimalSerializer
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class TicketResponse(
    val id: Long,
    val reservationFlightId: Long,
    val passengerId: Long,
    val ticketNumber: String,
    val status: TicketStatus,
    val seatNumber: String? = null,
    @Serializable(with = BigDecimalSerializer::class)
    val baseFare: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val taxes: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val seatSelectionPrice: BigDecimal,
    val baggages: List<BookedBaggageResponse>
)

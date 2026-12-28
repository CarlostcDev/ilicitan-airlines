package com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response

import com.carlostcdev.ilicitanairlines.model.enums.TicketStatus
import com.carlostcdev.ilicitanairlines.util.serializers.OffsetDateTimeSerializer
import kotlinx.serialization.Serializable
import java.time.OffsetDateTime

@Serializable
data class BoardingPassResponse(
    val id: Long,
    val ticketId: Long,
    val passengerName: String,
    val bookingReference: String,
    val flightId: Long,
    val flightNumber: String,
    val originIata: String,
    val destinationIata: String,
    @Serializable(with = OffsetDateTimeSerializer::class)
    val departureUtc: OffsetDateTime,
    val cabinClassCode: String,
    val seatNumber: String,
    val qrPayload: String,
    val terminal: String? = null,
    val gate: String? = null,
    val boardingGroup: String? = null,
    val boardingZone: String? = null,
    val status: TicketStatus,
    @Serializable(with = OffsetDateTimeSerializer::class)
    val issuedAtUtc: OffsetDateTime
)

package com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response

import com.carlostcdev.ilicitanairlines.model.enums.CommercialFareType
import com.carlostcdev.ilicitanairlines.model.enums.FlightStatus
import com.carlostcdev.ilicitanairlines.model.enums.ReservationFlightStatus
import com.carlostcdev.ilicitanairlines.util.serializers.BigDecimalSerializer
import com.carlostcdev.ilicitanairlines.util.serializers.OffsetDateTimeSerializer
import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.time.OffsetDateTime

@Serializable
data class ReservationFlightResponse(
    val id: Long,
    val segmentNumber: Int,
    val status: ReservationFlightStatus,
    val flightId: Long,
    val flightNumber: String,
    val originIata: String,
    val destinationIata: String,
    val originTimezone: String,
    val destinationTimezone: String,
    @Serializable(with = OffsetDateTimeSerializer::class)
    val scheduledDepartureUtc: OffsetDateTime,
    @Serializable(with = OffsetDateTimeSerializer::class)
    val scheduledArrivalUtc: OffsetDateTime,
    @Serializable(with = OffsetDateTimeSerializer::class)
    val estimatedDepartureUtc: OffsetDateTime? = null,
    @Serializable(with = OffsetDateTimeSerializer::class)
    val estimatedArrivalUtc: OffsetDateTime? = null,
    val flightStatus: FlightStatus,
    val cabinClassCode: String,
    val commercialFareCode: CommercialFareType,
    val refundable: Boolean,
    val changeable: Boolean,
    val starlink: Boolean,
    val freeSeatSelection: Boolean,
    val freeMeal: Boolean,
    @Serializable(with = BigDecimalSerializer::class)
    val baggageAllowance: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val priceAmount: BigDecimal,
    @Serializable(with = OffsetDateTimeSerializer::class)
    val checkinOpensAtUtc: OffsetDateTime,
    @Serializable(with = OffsetDateTimeSerializer::class)
    val checkinClosesAtUtc: OffsetDateTime,
    val checkedIn: Boolean
)

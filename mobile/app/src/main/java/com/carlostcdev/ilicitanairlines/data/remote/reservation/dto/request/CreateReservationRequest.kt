package com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request

import com.carlostcdev.ilicitanairlines.model.enums.DocumentType
import com.carlostcdev.ilicitanairlines.model.enums.Gender
import com.carlostcdev.ilicitanairlines.util.serializers.LocalDateSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data class CreateReservationRequest(
    val checkoutToken: String,
    val contactEmail: String? = null,
    val contactPhone: String? = null,
    val adultPassengers: Int,
    val minorPassengers: Int,
    val passengers: List<Passenger>,
    val segments: List<Segment>
) {
    @Serializable
    data class Passenger(
        val passengerNumber: Int,
        val firstName: String,
        val lastName: String,
        @Serializable(with = LocalDateSerializer::class)
        val birthDate: LocalDate,
        val gender: Gender,
        val nationalityCountry: String,
        val documentType: DocumentType,
        val documentNumber: String,
        val issuingCountry: String,
        @Serializable(with = LocalDateSerializer::class)
        val documentExpiryDate: LocalDate
    )

    @Serializable
    data class Segment(
        val fareId: Long,
        val commercialFareId: Long,
        val passengers: List<PassengerSelection>
    )

    @Serializable
    data class PassengerSelection(
        val passengerNumber: Int,
        val seatId: Long? = null,
        val baggageOptionIds: List<Long>
    )
}
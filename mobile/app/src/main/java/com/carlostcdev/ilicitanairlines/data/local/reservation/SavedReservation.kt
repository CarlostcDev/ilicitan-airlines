package com.carlostcdev.ilicitanairlines.data.local.reservation

import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.ReservationAccessRequest
import kotlinx.serialization.Serializable

@Serializable
data class SavedReservation(
    val reservationId: Long,
    val bookingReference: String,
    val passengerName: String
) {
    fun toRequest() = ReservationAccessRequest(bookingReference, passengerName)
}

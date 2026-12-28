package com.carlostcdev.ilicitanairlines.data.remote.reservation.repository

import com.carlostcdev.ilicitanairlines.data.local.reservation.SavedReservation

sealed interface ReservationAccess {
    val reservationId: Long

    data class Account(override val reservationId: Long, val sessionId: String) : ReservationAccess

    data class Saved(val reservation: SavedReservation) : ReservationAccess {
        override val reservationId: Long get() = reservation.reservationId
    }
}

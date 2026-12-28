package com.carlostcdev.ilicitanairlines.data.remote.seat.repository

import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatMapResponse

interface SeatRepository {
    suspend fun getSeatMap(flightId: Long, cabinClass: String, commercialFareId: Long): SeatMapResponse
}
package com.carlostcdev.ilicitanairlines.data.remote.seat.repository

import com.carlostcdev.ilicitanairlines.data.remote.seat.dto.response.SeatMapResponse
import com.carlostcdev.ilicitanairlines.data.remote.seat.service.SeatApiService
import javax.inject.Inject

class NetworkSeatRepository @Inject constructor(
    private val seatApiService: SeatApiService
) : SeatRepository {
    override suspend fun getSeatMap(flightId: Long, cabinClass: String, commercialFareId: Long): SeatMapResponse =
        seatApiService.getSeatMap(flightId, cabinClass, commercialFareId)
}
package com.carlostcdev.ilicitanairlines.data.remote.airport.repository

import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse

interface AirportRepository {
    suspend fun getDepartureAirports(): List<AirportResponse>
    suspend fun getArrivalAirports(id: Long): List<AirportResponse>
}
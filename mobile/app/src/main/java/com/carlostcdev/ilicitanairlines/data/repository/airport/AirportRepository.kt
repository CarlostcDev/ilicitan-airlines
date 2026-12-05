package com.carlostcdev.ilicitanairlines.data.repository.airport

import com.carlostcdev.ilicitanairlines.model.Airport

interface AirportRepository {
    suspend fun getDepartureAirports(): List<Airport>
    suspend fun getArrivalAirports(id: Long): List<Airport>
}
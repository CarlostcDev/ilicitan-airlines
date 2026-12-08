package com.carlostcdev.ilicitanairlines.data.remote.airport.repository

import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.data.remote.airport.service.AirportApiService
import javax.inject.Inject

class NetworkAirportRepository @Inject constructor(
    private val airportApiService: AirportApiService
) : AirportRepository {
    override suspend fun getDepartureAirports(): List<AirportResponse> {
        return airportApiService.getDepartureAirports()
    }

    override suspend fun getArrivalAirports(id: Long): List<AirportResponse> {
        return airportApiService.getArrivalAirports(id)
    }
}
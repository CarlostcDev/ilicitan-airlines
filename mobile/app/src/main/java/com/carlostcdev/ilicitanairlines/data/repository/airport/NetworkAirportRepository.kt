package com.carlostcdev.ilicitanairlines.data.repository.airport

import com.carlostcdev.ilicitanairlines.data.remote.AirportApiService
import com.carlostcdev.ilicitanairlines.model.Airport
import javax.inject.Inject

class NetworkAirportRepository @Inject constructor(
    private val airportApiService: AirportApiService
) : AirportRepository {
    override suspend fun getDepartureAirports(): List<Airport> {
        return airportApiService.getDepartureAirports()
    }

    override suspend fun getArrivalAirports(id: Long): List<Airport> {
        return airportApiService.getArrivalAirports(id)
    }
}
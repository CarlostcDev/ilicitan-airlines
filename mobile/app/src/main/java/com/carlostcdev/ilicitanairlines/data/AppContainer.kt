package com.carlostcdev.ilicitanairlines.data

import com.carlostcdev.ilicitanairlines.data.remote.AirportApiService
import com.carlostcdev.ilicitanairlines.data.remote.FlightApiService
import com.carlostcdev.ilicitanairlines.data.repository.airport.AirportRepository
import com.carlostcdev.ilicitanairlines.data.repository.airport.NetworkAirportRepository
import com.carlostcdev.ilicitanairlines.data.repository.flight.FlightRepository
import com.carlostcdev.ilicitanairlines.data.repository.flight.NetworkFlightRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

interface AppContainer {
    val airportRepository: AirportRepository
    val flightRepository: FlightRepository
}

class DefaultAppContainer : AppContainer {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.ilicitan-airlines.com/")
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    private val airportApiService: AirportApiService by lazy {
        retrofit.create(AirportApiService::class.java)
    }

    private val flightApiService: FlightApiService by lazy {
        retrofit.create(FlightApiService::class.java)
    }

    override val airportRepository: AirportRepository by lazy {
        NetworkAirportRepository(airportApiService)
    }

    override val flightRepository: FlightRepository by lazy {
        NetworkFlightRepository(flightApiService)
    }
}
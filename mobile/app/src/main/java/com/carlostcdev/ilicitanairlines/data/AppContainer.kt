package com.carlostcdev.ilicitanairlines.data

import com.carlostcdev.ilicitanairlines.data.remote.AirportApiService
import com.carlostcdev.ilicitanairlines.data.repository.AirportRepository
import com.carlostcdev.ilicitanairlines.data.repository.NetworkAirportRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

interface AppContainer {
    val airportRepository: AirportRepository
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

    override val airportRepository: AirportRepository by lazy {
        NetworkAirportRepository(airportApiService)
    }
}
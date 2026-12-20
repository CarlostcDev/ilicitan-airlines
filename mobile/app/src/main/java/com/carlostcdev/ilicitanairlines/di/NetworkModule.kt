package com.carlostcdev.ilicitanairlines.di

import com.carlostcdev.ilicitanairlines.data.remote.airport.service.AirportApiService
import com.carlostcdev.ilicitanairlines.data.remote.auth.service.AuthApiService
import com.carlostcdev.ilicitanairlines.data.remote.baggage.service.BaggageOptionApiService
import com.carlostcdev.ilicitanairlines.data.remote.flight.service.FlightApiService
import com.carlostcdev.ilicitanairlines.data.remote.seat.service.SeatApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json {
        return Json { ignoreUnknownKeys = true }
    }

    @Provides
    @Singleton
    fun provideRetrofit(json: Json): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.ilicitan-airlines.com/")
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun provideAirportApiService(retrofit: Retrofit): AirportApiService {
        return retrofit.create(AirportApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideFlightApiService(retrofit: Retrofit): FlightApiService {
        return retrofit.create(FlightApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideBaggageOptionApiService(retrofit: Retrofit): BaggageOptionApiService {
        return retrofit.create(BaggageOptionApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSeatApiService(retrofit: Retrofit): SeatApiService {
        return retrofit.create(SeatApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }
}
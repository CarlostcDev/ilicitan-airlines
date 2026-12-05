package com.carlostcdev.ilicitanairlines.di

import com.carlostcdev.ilicitanairlines.data.repository.airport.AirportRepository
import com.carlostcdev.ilicitanairlines.data.repository.airport.NetworkAirportRepository
import com.carlostcdev.ilicitanairlines.data.repository.flight.FlightRepository
import com.carlostcdev.ilicitanairlines.data.repository.flight.NetworkFlightRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindAirportRepository(repository: NetworkAirportRepository): AirportRepository

    @Binds
    @Singleton
    abstract fun bindFlightRepository(repository: NetworkFlightRepository): FlightRepository
}
package com.carlostcdev.ilicitanairlines.di

import com.carlostcdev.ilicitanairlines.data.remote.airport.repository.AirportRepository
import com.carlostcdev.ilicitanairlines.data.remote.airport.repository.NetworkAirportRepository
import com.carlostcdev.ilicitanairlines.data.remote.auth.repository.AuthRepository
import com.carlostcdev.ilicitanairlines.data.remote.auth.repository.NetworkAuthRepository
import com.carlostcdev.ilicitanairlines.data.remote.baggage.repository.BaggageRepository
import com.carlostcdev.ilicitanairlines.data.remote.baggage.repository.NetworkBaggageRepository
import com.carlostcdev.ilicitanairlines.data.remote.flight.repository.FlightRepository
import com.carlostcdev.ilicitanairlines.data.remote.flight.repository.NetworkFlightRepository
import com.carlostcdev.ilicitanairlines.data.remote.payment.repository.NetworkPaymentRepository
import com.carlostcdev.ilicitanairlines.data.remote.payment.repository.PaymentRepository
import com.carlostcdev.ilicitanairlines.data.remote.reservation.repository.NetworkReservationRepository
import com.carlostcdev.ilicitanairlines.data.remote.reservation.repository.ReservationRepository
import com.carlostcdev.ilicitanairlines.data.remote.seat.repository.NetworkSeatRepository
import com.carlostcdev.ilicitanairlines.data.remote.seat.repository.SeatRepository
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.repository.NetworkUserAccountRepository
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.repository.UserAccountRepository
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

    @Binds
    @Singleton
    abstract fun bindBaggageRepository(repository: NetworkBaggageRepository): BaggageRepository

    @Binds
    @Singleton
    abstract fun bindSeatRepository(repository: NetworkSeatRepository): SeatRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(repository: NetworkAuthRepository): AuthRepository

    @Binds
    @Singleton
    abstract fun bindUserAccountRepository(repository: NetworkUserAccountRepository): UserAccountRepository

    @Binds
    @Singleton
    abstract fun bindReservationRepository(repository: NetworkReservationRepository): ReservationRepository

    @Binds
    @Singleton
    abstract fun bindPaymentRepository(repository: NetworkPaymentRepository): PaymentRepository
}
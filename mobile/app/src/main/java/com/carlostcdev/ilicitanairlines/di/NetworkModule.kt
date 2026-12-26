package com.carlostcdev.ilicitanairlines.di

import com.carlostcdev.ilicitanairlines.data.network.AuthInterceptor
import com.carlostcdev.ilicitanairlines.data.network.TokenAuthenticator
import com.carlostcdev.ilicitanairlines.data.remote.airport.service.AirportApiService
import com.carlostcdev.ilicitanairlines.data.remote.auth.service.AuthApiService
import com.carlostcdev.ilicitanairlines.data.remote.baggage.service.BaggageOptionApiService
import com.carlostcdev.ilicitanairlines.data.remote.flight.service.FlightApiService
import com.carlostcdev.ilicitanairlines.data.remote.payment.service.PaymentApiService
import com.carlostcdev.ilicitanairlines.data.remote.reservation.service.ReservationApiService
import com.carlostcdev.ilicitanairlines.data.remote.seat.service.SeatApiService
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.service.UserAccountApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val BASE_URL = "https://api.ilicitan-airlines.com/"

    @Provides
    @Singleton
    fun provideJson(): Json {
        return Json { ignoreUnknownKeys = true }
    }

    @Provides
    @Singleton
    fun provideRetrofit(json: Json): Retrofit {
        val client = OkHttpClient.Builder()
            .followRedirects(false)
            .followSslRedirects(false)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    @Authenticated
    fun provideAuthenticatedRetrofit(
        json: Json,
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator
    ): Retrofit {
        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .followRedirects(false)
            .followSslRedirects(false)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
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

    @Provides
    @Singleton
    fun provideUserAccountApiService(@Authenticated retrofit: Retrofit): UserAccountApiService {
        return retrofit.create(UserAccountApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideReservationApiService(retrofit: Retrofit): ReservationApiService {
        return retrofit.create(ReservationApiService::class.java)
    }

    @Provides
    @Singleton
    @Authenticated
    fun provideAuthenticatedReservationApiService(@Authenticated retrofit: Retrofit): ReservationApiService {
        return retrofit.create(ReservationApiService::class.java)
    }

    @Provides
    @Singleton
    fun providePaymentApiService(retrofit: Retrofit): PaymentApiService {
        return retrofit.create(PaymentApiService::class.java)
    }

    @Provides
    @Singleton
    @Authenticated
    fun provideAuthenticatedPaymentApiService(@Authenticated retrofit: Retrofit): PaymentApiService {
        return retrofit.create(PaymentApiService::class.java)
    }
}
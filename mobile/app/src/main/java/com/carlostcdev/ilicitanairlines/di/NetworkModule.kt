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
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    private fun clientBuilder(): OkHttpClient.Builder = OkHttpClient.Builder()
        .followRedirects(false)
        .followSslRedirects(false)

    private fun createRetrofit(json: Json, client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(json: Json): Retrofit = createRetrofit(json, clientBuilder().build())

    @Provides
    @Singleton
    @Authenticated
    fun provideAuthenticatedRetrofit(
        json: Json,
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator
    ): Retrofit = createRetrofit(
        json,
        clientBuilder()
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .build()
    )

    @Provides
    @Singleton
    fun provideAirportApiService(retrofit: Retrofit): AirportApiService = retrofit.create(AirportApiService::class.java)

    @Provides
    @Singleton
    fun provideFlightApiService(retrofit: Retrofit): FlightApiService = retrofit.create(FlightApiService::class.java)

    @Provides
    @Singleton
    fun provideBaggageOptionApiService(retrofit: Retrofit): BaggageOptionApiService = retrofit.create(BaggageOptionApiService::class.java)

    @Provides
    @Singleton
    fun provideSeatApiService(retrofit: Retrofit): SeatApiService = retrofit.create(SeatApiService::class.java)

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService = retrofit.create(AuthApiService::class.java)

    @Provides
    @Singleton
    fun provideUserAccountApiService(@Authenticated retrofit: Retrofit): UserAccountApiService = retrofit.create(UserAccountApiService::class.java)

    @Provides
    @Singleton
    fun provideReservationApiService(retrofit: Retrofit): ReservationApiService = retrofit.create(ReservationApiService::class.java)

    @Provides
    @Singleton
    @Authenticated
    fun provideAuthenticatedReservationApiService(@Authenticated retrofit: Retrofit): ReservationApiService = retrofit.create(ReservationApiService::class.java)

    @Provides
    @Singleton
    fun providePaymentApiService(retrofit: Retrofit): PaymentApiService = retrofit.create(PaymentApiService::class.java)

    @Provides
    @Singleton
    @Authenticated
    fun provideAuthenticatedPaymentApiService(@Authenticated retrofit: Retrofit): PaymentApiService = retrofit.create(PaymentApiService::class.java)
}
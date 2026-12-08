package com.carlostcdev.ilicitanairlines.data.remote.baggage.service

import com.carlostcdev.ilicitanairlines.data.remote.baggage.dto.response.BaggageOptionResponse
import retrofit2.http.GET

interface BaggageOptionApiService {
    @GET("baggage-options")
    suspend fun getAllActiveBaggageOptions(): List<BaggageOptionResponse>
}
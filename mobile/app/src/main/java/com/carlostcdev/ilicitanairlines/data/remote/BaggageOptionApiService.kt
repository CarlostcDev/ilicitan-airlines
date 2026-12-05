package com.carlostcdev.ilicitanairlines.data.remote

import com.carlostcdev.ilicitanairlines.data.remote.dto.response.BaggageOptionResponse
import retrofit2.http.GET

interface BaggageOptionApiService {
    @GET("baggage-options")
    suspend fun getAllActiveBaggageOptions(): List<BaggageOptionResponse>
}
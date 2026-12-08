package com.carlostcdev.ilicitanairlines.data.remote.baggage.repository

import com.carlostcdev.ilicitanairlines.data.remote.baggage.dto.response.BaggageOptionResponse


interface BaggageRepository {
    suspend fun getAllActiveBaggageOptions(): List<BaggageOptionResponse>
}
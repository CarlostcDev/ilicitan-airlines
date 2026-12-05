package com.carlostcdev.ilicitanairlines.data.repository.baggage

import com.carlostcdev.ilicitanairlines.data.remote.dto.response.BaggageOptionResponse


interface BaggageRepository {
    suspend fun getAllActiveBaggageOptions(): List<BaggageOptionResponse>
}
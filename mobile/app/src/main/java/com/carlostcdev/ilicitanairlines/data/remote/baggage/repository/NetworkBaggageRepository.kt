package com.carlostcdev.ilicitanairlines.data.remote.baggage.repository

import com.carlostcdev.ilicitanairlines.data.remote.baggage.dto.response.BaggageOptionResponse
import com.carlostcdev.ilicitanairlines.data.remote.baggage.service.BaggageOptionApiService
import javax.inject.Inject

class NetworkBaggageRepository @Inject constructor(
    private val baggageOptionApiService: BaggageOptionApiService
) : BaggageRepository {
    override suspend fun getAllActiveBaggageOptions(): List<BaggageOptionResponse> {
        return baggageOptionApiService.getAllActiveBaggageOptions()
    }
}
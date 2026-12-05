package com.carlostcdev.ilicitanairlines.data.repository.baggage

import com.carlostcdev.ilicitanairlines.data.remote.BaggageOptionApiService
import com.carlostcdev.ilicitanairlines.data.remote.dto.response.BaggageOptionResponse
import javax.inject.Inject

class NetworkBaggageRepository @Inject constructor(
    private val baggageOptionApiService: BaggageOptionApiService
) : BaggageRepository {
    override suspend fun getAllActiveBaggageOptions(): List<BaggageOptionResponse> {
        return baggageOptionApiService.getAllActiveBaggageOptions()
    }
}
package com.carlostcdev.ilicitanairlines.data.remote.payment.repository

import com.carlostcdev.ilicitanairlines.data.network.SessionTag
import com.carlostcdev.ilicitanairlines.data.remote.payment.dto.request.CreatePaymentCheckoutRequest
import com.carlostcdev.ilicitanairlines.data.remote.payment.dto.response.PaymentCheckoutResponse
import com.carlostcdev.ilicitanairlines.data.remote.payment.dto.response.PaymentStatusResponse
import com.carlostcdev.ilicitanairlines.data.remote.payment.service.PaymentApiService
import com.carlostcdev.ilicitanairlines.di.Authenticated
import javax.inject.Inject

class NetworkPaymentRepository @Inject constructor(
    private val paymentApiService: PaymentApiService,
    @param:Authenticated private val authenticatedPaymentApiService: PaymentApiService
) : PaymentRepository {
    override suspend fun createCheckout(request: CreatePaymentCheckoutRequest, sessionId: String?): PaymentCheckoutResponse {
        return getApiService(sessionId).createCheckout(request, sessionId?.let(::SessionTag))
    }

    override suspend fun getPaymentStatus(reservationId: Long, checkoutToken: String, sessionId: String?): PaymentStatusResponse {
        return getApiService(sessionId).getPaymentStatus(reservationId, checkoutToken, sessionId?.let(::SessionTag))
    }

    private fun getApiService(sessionId: String?): PaymentApiService {
        return if (sessionId == null) paymentApiService else authenticatedPaymentApiService
    }
}
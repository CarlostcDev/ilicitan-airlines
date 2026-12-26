package com.carlostcdev.ilicitanairlines.data.remote.payment.repository

import com.carlostcdev.ilicitanairlines.data.remote.payment.dto.request.CreatePaymentCheckoutRequest
import com.carlostcdev.ilicitanairlines.data.remote.payment.dto.response.PaymentCheckoutResponse
import com.carlostcdev.ilicitanairlines.data.remote.payment.dto.response.PaymentStatusResponse

interface PaymentRepository {
    suspend fun createCheckout(request: CreatePaymentCheckoutRequest, sessionId: String?): PaymentCheckoutResponse
    suspend fun getPaymentStatus(reservationId: Long, checkoutToken: String, sessionId: String?): PaymentStatusResponse
}
package com.carlostcdev.ilicitanairlines.data.remote.payment.service

import com.carlostcdev.ilicitanairlines.data.network.SessionTag
import com.carlostcdev.ilicitanairlines.data.remote.payment.dto.request.CreatePaymentCheckoutRequest
import com.carlostcdev.ilicitanairlines.data.remote.payment.dto.response.PaymentCheckoutResponse
import com.carlostcdev.ilicitanairlines.data.remote.payment.dto.response.PaymentStatusResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Tag

interface PaymentApiService {
    @POST("payments/checkout")
    suspend fun createCheckout(
        @Body request: CreatePaymentCheckoutRequest,
        @Tag sessionTag: SessionTag?
    ): PaymentCheckoutResponse

    @GET("payments/{reservationId}/status")
    suspend fun getPaymentStatus(
        @Path("reservationId") reservationId: Long,
        @Header("X-Checkout-Token") checkoutToken: String,
        @Tag sessionTag: SessionTag?
    ): PaymentStatusResponse
}
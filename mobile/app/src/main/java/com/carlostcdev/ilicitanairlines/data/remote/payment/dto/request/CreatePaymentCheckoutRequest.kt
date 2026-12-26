package com.carlostcdev.ilicitanairlines.data.remote.payment.dto.request

import kotlinx.serialization.Serializable

@Serializable
data class CreatePaymentCheckoutRequest(
    val reservationId: Long,
    val checkoutToken: String
)
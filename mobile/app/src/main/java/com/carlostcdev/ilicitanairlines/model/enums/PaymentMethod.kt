package com.carlostcdev.ilicitanairlines.model.enums

import kotlinx.serialization.Serializable

@Serializable
enum class PaymentMethod {
    CARD,
    GOOGLE_PAY,
    PAYPAL,
    REVOLUT_PAY,
    BIZUM,
    PAY_BY_BANK
}
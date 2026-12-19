package com.carlostcdev.ilicitanairlines.data.remote.baggage

import com.carlostcdev.ilicitanairlines.data.remote.baggage.dto.response.BaggageOptionResponse
import com.carlostcdev.ilicitanairlines.model.Baggage

fun BaggageOptionResponse.toBaggage(): Baggage =
    Baggage(
        id = id,
        name = name,
        type = type,
        weight = weight,
        height = height,
        width = width,
        length = length,
        price = price,
        included = price == 0.0
    )
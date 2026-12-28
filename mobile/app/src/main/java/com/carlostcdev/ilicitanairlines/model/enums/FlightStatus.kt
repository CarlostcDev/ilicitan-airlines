package com.carlostcdev.ilicitanairlines.model.enums

import androidx.annotation.StringRes
import com.carlostcdev.ilicitanairlines.R
import kotlinx.serialization.Serializable

@Serializable
enum class FlightStatus(@param:StringRes val title: Int) {
    SCHEDULED(R.string.flight_scheduled),
    BOARDING(R.string.flight_boarding),
    DEPARTED(R.string.flight_departed),
    ARRIVED(R.string.flight_arrived),
    DELAYED(R.string.flight_delayed),
    CANCELLED(R.string.flight_cancelled)
}

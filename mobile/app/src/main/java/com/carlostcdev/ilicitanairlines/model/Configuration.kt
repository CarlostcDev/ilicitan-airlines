package com.carlostcdev.ilicitanairlines.model

import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.model.enums.MeasurementType
import com.carlostcdev.ilicitanairlines.model.enums.TimeFormatType

data class Configuration(
    val airportIata: String? = null,
    val cabinClass: CabinClassType = CabinClassType.ECONOMY,
    val timeFormat: TimeFormatType = TimeFormatType.HOUR_24,
    val measurement: MeasurementType = MeasurementType.METRIC
)
package com.carlostcdev.ilicitanairlines.model.enums

import androidx.annotation.StringRes
import com.carlostcdev.ilicitanairlines.R
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class TimeFormatType(
    @param:StringRes val title: Int,
    val formatter: DateTimeFormatter
) {
    HOUR_24(
        R.string.settings_time_24,
        DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
    ),
    HOUR_12(
        R.string.settings_time_12,
        DateTimeFormatter.ofPattern("h:mm a", Locale.US)
    )
}
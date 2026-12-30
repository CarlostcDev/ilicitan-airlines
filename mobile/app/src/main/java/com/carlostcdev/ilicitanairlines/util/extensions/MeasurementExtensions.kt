package com.carlostcdev.ilicitanairlines.util.extensions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.Baggage
import com.carlostcdev.ilicitanairlines.ui.theme.LocalTravelConfiguration
import java.text.NumberFormat

@Composable
fun Double.formatWeight(): String {
    val measurement = LocalTravelConfiguration.current.measurement
    val locale = LocalConfiguration.current.locales[0]

    val value = remember(this, measurement, locale) {
        NumberFormat.getNumberInstance(locale).apply {
            maximumFractionDigits = 1
        }.format(measurement.convertWeight(this@formatWeight))
    }

    return stringResource(
        R.string.measurement_weight,
        value,
        stringResource(measurement.weightUnit)
    )
}

@Composable
fun Baggage.formatDimensions(): String {
    val measurement = LocalTravelConfiguration.current.measurement
    val locale = LocalConfiguration.current.locales[0]

    val formatter = remember(locale) {
        NumberFormat.getNumberInstance(locale).apply {
            maximumFractionDigits = 1
        }
    }

    return stringResource(
        R.string.measurement_dimensions,
        formatter.format(measurement.convertLength(length)),
        formatter.format(measurement.convertLength(width)),
        formatter.format(measurement.convertLength(height)),
        stringResource(measurement.lengthUnit),
        weight.formatWeight()
    )
}

@Composable
fun Baggage.weightDescription(description: String): String =
    stringResource(R.string.measurement_description, weight.formatWeight(), description)
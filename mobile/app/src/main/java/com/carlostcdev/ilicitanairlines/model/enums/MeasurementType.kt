package com.carlostcdev.ilicitanairlines.model.enums

import androidx.annotation.StringRes
import com.carlostcdev.ilicitanairlines.R

enum class MeasurementType(
    @param:StringRes val title: Int,
    @param:StringRes val weightUnit: Int,
    @param:StringRes val lengthUnit: Int,
    private val weightFactor: Double,
    private val lengthFactor: Double
) {
    METRIC(
        R.string.settings_metric,
        R.string.unit_kg,
        R.string.unit_cm,
        1.0,
        1.0
    ),
    IMPERIAL(
        R.string.settings_imperial,
        R.string.unit_lb,
        R.string.unit_in,
        1.0 / 0.45359237,
        1.0 / 2.54
    );

    fun convertWeight(kilograms: Double): Double = kilograms * weightFactor

    fun convertLength(centimeters: Int): Double = centimeters * lengthFactor
}
package com.carlostcdev.ilicitanairlines.util.extensions

import java.text.Normalizer
import java.util.Locale

private val diacriticalMarks = Regex("\\p{M}+")

fun String.normalizeSearch(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(diacriticalMarks, "")
        .lowercase(Locale.ROOT)
        .trim()
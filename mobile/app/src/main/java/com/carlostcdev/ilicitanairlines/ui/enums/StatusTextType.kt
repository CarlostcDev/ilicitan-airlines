package com.carlostcdev.ilicitanairlines.ui.enums

enum class StatusTextType {
    SUCCESS,
    WARN,
    ALERT;

    companion object {
        fun fromStatus(status: String): StatusTextType = when (status.trim().lowercase()) {
            "en hora" -> SUCCESS
            "con retraso" -> WARN
            "cancelado" -> ALERT
            else -> WARN
        }
    }
}
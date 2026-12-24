package com.carlostcdev.ilicitanairlines.ui.enums

enum class StatusTextType {
    SUCCESS,
    WARN,
    ALERT;

    companion object {
        fun fromStatus(status: String): StatusTextType = when (status) {
            "SCHEDULED" -> SUCCESS
            "DELAYED" -> WARN
            "CANCELLED" -> ALERT
            else -> WARN
        }
    }
}
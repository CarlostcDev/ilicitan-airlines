package com.carlostcdev.ilicitanairlines.ui.enums

import com.carlostcdev.ilicitanairlines.model.enums.TravelType

enum class SearchTab(val travelType: TravelType?) {
    ROUND_TRIP(TravelType.ROUND_TRIP),
    ONE_WAY(TravelType.ONE_WAY),
    GLOBAL(null);

    companion object {
        fun fromTravelType(travelType: TravelType): SearchTab = when (travelType) {
            TravelType.ROUND_TRIP -> ROUND_TRIP
            TravelType.ONE_WAY -> ONE_WAY
        }
    }
}
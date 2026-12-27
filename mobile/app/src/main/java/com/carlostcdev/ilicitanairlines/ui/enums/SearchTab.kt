package com.carlostcdev.ilicitanairlines.ui.enums

import androidx.annotation.StringRes
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.enums.TravelType

enum class SearchTab(val travelType: TravelType?, @StringRes val tabName: Int) {
    ROUND_TRIP(TravelType.ROUND_TRIP, R.string.search_tab_round_trip),
    ONE_WAY(TravelType.ONE_WAY, R.string.search_tab_one_way),
    GLOBAL(null, R.string.search_tab_global);

    companion object {
        fun fromTravelType(travelType: TravelType): SearchTab = when (travelType) {
            TravelType.ROUND_TRIP -> ROUND_TRIP
            TravelType.ONE_WAY -> ONE_WAY
        }
    }
}
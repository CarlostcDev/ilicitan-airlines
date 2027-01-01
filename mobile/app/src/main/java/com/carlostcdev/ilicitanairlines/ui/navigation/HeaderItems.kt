package com.carlostcdev.ilicitanairlines.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import com.carlostcdev.ilicitanairlines.R

object HeaderItems {
    data class HeaderItem(
        val key: NavKey,
        @StringRes val label: Int,
        @DrawableRes val icon: Int?,
        val type: HeaderBarType,
        val isBack: Boolean = false,
    )

    enum class HeaderBarType {
        PAGE_HEADER,
        BOOKING_HEADER,
        USER_HEADER
    }

    fun getHeaderItem(currentKey: NavKey?, isLogged: Boolean): HeaderItem? = when (currentKey) {
        Reservations -> HeaderItem(currentKey, R.string.reservations, R.drawable.ic_aircraft, HeaderBarType.PAGE_HEADER)
        Profile -> if (isLogged) HeaderItem(currentKey, R.string.profile, R.drawable.ic_user, HeaderBarType.PAGE_HEADER) else null
        Register -> if (!isLogged) HeaderItem(currentKey, R.string.profile, R.drawable.ic_user, HeaderBarType.PAGE_HEADER) else null
        Settings -> HeaderItem(currentKey, R.string.settings, R.drawable.ic_menu, HeaderBarType.PAGE_HEADER)
        is Flights -> HeaderItem(currentKey, if (currentKey.isReturn) R.string.inbound_flights else R.string.outbound_flights, if (currentKey.isReturn) R.drawable.ic_flight_land else R.drawable.ic_flight_takeoff, HeaderBarType.BOOKING_HEADER, true)
        Baggages -> HeaderItem(currentKey, R.string.baggage_title, R.drawable.ic_baggage, HeaderBarType.BOOKING_HEADER, true)
        is Seats -> HeaderItem(currentKey, if (currentKey.isReturn) R.string.inbound_seats else R.string.outbound_seats, R.drawable.ic_seat, HeaderBarType.BOOKING_HEADER, true)
        Passengers -> HeaderItem(currentKey, R.string.passengers, R.drawable.ic_id_card, HeaderBarType.BOOKING_HEADER, true)
        Payment -> HeaderItem(currentKey, R.string.payment_title, R.drawable.ic_credit_card, HeaderBarType.BOOKING_HEADER, true)
        Home -> HeaderItem(currentKey, R.string.app_name, R.drawable.ic_ilicitan_airlines_banner, HeaderBarType.USER_HEADER)
        else -> null
    }
}
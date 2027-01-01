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
        val type: HeaderBarType
    )

    enum class HeaderBarType {
        PAGE_HEADER,
        BOOKING_HEADER,
        USER_HEADER
    }

    fun getHeaderItems(isLogged: Boolean, isReturn: Boolean): List<HeaderItem> = listOf(
        HeaderItem(Reservations, R.string.reservations, R.drawable.ic_aircraft, HeaderBarType.PAGE_HEADER),
        HeaderItem(if (isLogged) Profile else Register, R.string.profile, R.drawable.ic_user, HeaderBarType.PAGE_HEADER),
        HeaderItem(Settings, R.string.settings, R.drawable.ic_menu, HeaderBarType.PAGE_HEADER),

        HeaderItem(Flights(), if (isReturn) R.string.outbound_flights else R.string.inbound_flights, if (isReturn) R.drawable.ic_flight_takeoff else R.drawable.ic_flight_land, HeaderBarType.BOOKING_HEADER),
        HeaderItem(Baggages, R.string.baggage_title, R.drawable.ic_baggage, HeaderBarType.BOOKING_HEADER),
        HeaderItem(Seats(), if (isReturn) R.string.outbound_seats else R.string.inbound_seats, R.drawable.ic_seat, HeaderBarType.BOOKING_HEADER),
        HeaderItem(Passengers, R.string.passengers, R.drawable.ic_id_card, HeaderBarType.BOOKING_HEADER),
        HeaderItem(Payment, R.string.payment_title, R.drawable.ic_credit_card, HeaderBarType.BOOKING_HEADER),

        HeaderItem(Home, R.string.app_name, R.drawable.ic_ilicitan_airlines_banner, HeaderBarType.USER_HEADER)
    )
}
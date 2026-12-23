package com.carlostcdev.ilicitanairlines.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import com.carlostcdev.ilicitanairlines.R

object FooterItems {
    data class FooterItem(
        val key: NavKey,
        @StringRes val label: Int,
        @DrawableRes val icon: Int
    )

    fun get(isLogged: Boolean): List<FooterItem> = listOf(
        FooterItem(Home, R.string.home, R.drawable.ic_home),
        FooterItem(Search, R.string.search, R.drawable.ic_search),
        FooterItem(Reservations, R.string.reservations, R.drawable.ic_aircraft),
        FooterItem(if (isLogged) Profile else Register, R.string.profile, R.drawable.ic_user),
        FooterItem(Configuration, R.string.more, R.drawable.ic_menu)
    )
}
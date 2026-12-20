package com.carlostcdev.ilicitanairlines.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.FooterItem

@Composable
fun footerItemList(isLogged: Boolean): List<FooterItem> = listOf(
    FooterItem(Home, stringResource(R.string.home), R.drawable.ic_home),
    FooterItem(Search, stringResource(R.string.search), R.drawable.ic_search),
    FooterItem(Reservations, stringResource(R.string.reservations), R.drawable.ic_aircraft),
    FooterItem(if(isLogged) Profile else Register, stringResource(R.string.profile), R.drawable.ic_user),
    FooterItem(Configuration, stringResource(R.string.more), R.drawable.ic_menu)
)
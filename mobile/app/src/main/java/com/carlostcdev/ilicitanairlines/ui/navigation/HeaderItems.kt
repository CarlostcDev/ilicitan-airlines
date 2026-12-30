package com.carlostcdev.ilicitanairlines.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation3.runtime.NavKey
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import com.carlostcdev.ilicitanairlines.ui.components.layouts.BookingHeaderBar
import com.carlostcdev.ilicitanairlines.ui.components.layouts.HeaderBar
import com.carlostcdev.ilicitanairlines.ui.components.layouts.HeaderHome
import com.carlostcdev.ilicitanairlines.ui.components.others.UserMenu
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingUiState
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun ScreenHeaderBar(
    currentKey: NavKey?,
    booking: BookingUiState,
    onBack: () -> Unit,
    user: UserAccountResponse?,
    isLogged: Boolean,
    onNavigateToLogin: () -> Unit,
    onProfile: () -> Unit,
    onLogout: () -> Unit,
    onSettings: () -> Unit,
    onReservations: () -> Unit
) {
    val [title, icon] = when (currentKey) {
        is Home -> return HeaderHome(
            user = user,
            isLogged = isLogged,
            onNavigateToLogin = onNavigateToLogin,
            onProfile = onProfile,
            onLogout = onLogout,
            onSettings = onSettings,
            onReservations = onReservations
        )
        is Reservations -> return HeaderBar(
            onBack = null,
            title = stringResource(R.string.reservations),
            trailingContent = {
                UserMenu(
                    user = user,
                    isLogged = isLogged,
                    onNavigateToLogin = onNavigateToLogin,
                    onProfile = onProfile,
                    onLogout = onLogout,
                    borderColor = Palette.transparentSecondary,
                    onSettings = onSettings,
                    onReservations = onReservations
                )
            }
        )
        is Profile -> return HeaderBar(onBack = null, title = stringResource(R.string.profile), icon = R.drawable.ic_user)
        is Flights, is Seats -> null to null
        is Baggages -> R.string.baggage_title to R.drawable.ic_baggage
        is Passengers -> R.string.passengers to R.drawable.ic_id_card
        is Payment -> R.string.payment_title to R.drawable.ic_credit_card
        is Configuration -> return HeaderBar(
            onBack = null,
            title = stringResource(R.string.settings),
            icon = R.drawable.ic_settings
        )
        else -> return
    }

    BookingHeaderBar(
        onBack = onBack,
        icon = icon,
        currentKey = currentKey
    ) {
        if (title != null) {
            Text(
                text = stringResource(title),
                fontSize = AppTextSizes.t20,
                fontWeight = FontWeight.Bold,
                color = Palette.black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            val isReturn = when (currentKey) {
                is Flights -> currentKey.isReturn
                is Seats -> currentKey.isReturn
                else -> false
            }
            val origin = if (isReturn) booking.destinationAirport else booking.originAirport
            val destination = if (isReturn) booking.originAirport else booking.destinationAirport

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                Text(
                    text = origin?.iataCode.orEmpty(),
                    fontSize = AppTextSizes.t20,
                    fontWeight = FontWeight.Bold,
                    color = Palette.black
                )
                Icon(
                    painter = painterResource(R.drawable.ic_aircraft),
                    contentDescription = null,
                    tint = Palette.primary,
                    modifier = Modifier.size(AppDimensions.ic24).rotate(90f)
                )
                Text(
                    text = destination?.iataCode.orEmpty(),
                    fontSize = AppTextSizes.t20,
                    fontWeight = FontWeight.Bold,
                    color = Palette.black
                )
            }
        }
    }
}

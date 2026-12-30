package com.carlostcdev.ilicitanairlines.ui.components.layouts

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import com.carlostcdev.ilicitanairlines.ui.components.others.UserMenu
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing

@Composable
fun HeaderHome(
    user: UserAccountResponse?,
    isLogged: Boolean,
    onNavigateToLogin: () -> Unit,
    onProfile: () -> Unit,
    onLogout: () -> Unit,
    onSettings: () -> Unit,
    onReservations: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = AppSpacing.p24, vertical = AppSpacing.p8),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.ic_ilicitan_airlines_banner),
            contentDescription = stringResource(R.string.app_name),
            modifier = Modifier.height(AppDimensions.ic48)
        )
        UserMenu(
            user = user,
            isLogged = isLogged,
            onNavigateToLogin = onNavigateToLogin,
            onProfile = onProfile,
            onSettings = onSettings,
            onLogout = onLogout,
            onReservations = onReservations
        )
    }
}
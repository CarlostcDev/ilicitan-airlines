package com.carlostcdev.ilicitanairlines.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import com.carlostcdev.ilicitanairlines.ui.components.others.AnimatedWallpaper
import com.carlostcdev.ilicitanairlines.ui.components.others.LoadingOverlay
import com.carlostcdev.ilicitanairlines.ui.enums.AccountType
import com.carlostcdev.ilicitanairlines.ui.screens.home.components.FlightStatusSearchSheet
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.extensions.getTransparent
import java.time.LocalDate

@Composable
fun HomeScreen(
    user: UserAccountResponse?,
    accountType: AccountType,
    onRegister: () -> Unit,
    onAddFlight: () -> Unit,
    onSearch: () -> Unit,
    onReservations: () -> Unit,
    onCheckin: () -> Unit,
    onBoardingPasses: () -> Unit,
    onFlightStatus: (String, LocalDate) -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showFlightStatusSearch by rememberSaveable { mutableStateOf(false) }

    val buttons = when (accountType) {
        AccountType.GUEST -> listOf(
            Triple(R.drawable.ic_user, stringResource(R.string.create_account), onRegister),
            Triple(R.drawable.ic_aircraft, stringResource(R.string.add_flight), onAddFlight),
            Triple(R.drawable.ic_search, stringResource(R.string.book_flight), onSearch),
            Triple(R.drawable.ic_check, stringResource(R.string.flight_checkin), onCheckin),
            Triple(R.drawable.ic_cabin_class, stringResource(R.string.flight_status), { showFlightStatusSearch = true }),
            Triple(R.drawable.ic_help, stringResource(R.string.help_contact), onHelp)
        )
        AccountType.LOGGED -> listOf(
            Triple(R.drawable.ic_search, stringResource(R.string.book_flight), onSearch),
            Triple(R.drawable.ic_aircraft, stringResource(R.string.my_reservations), onReservations),
            Triple(R.drawable.ic_check, stringResource(R.string.flight_checkin), onCheckin),
            Triple(R.drawable.ic_flight_ticket, stringResource(R.string.boarding_passes), onBoardingPasses),
            Triple(R.drawable.ic_cabin_class, stringResource(R.string.flight_status), { showFlightStatusSearch = true }),
            Triple(R.drawable.ic_help, stringResource(R.string.help_contact), onHelp)
        )
        AccountType.INITIALIZING, AccountType.UNAUTHENTICATED -> emptyList()
    }
    var isLoading by remember { mutableStateOf(true) }
    val firstName = user?.firstName.orEmpty()
    val greeting = if (firstName.isNotBlank()) {
        stringResource(R.string.home_greeting, firstName)
    } else {
        stringResource(R.string.home_greeting_guest)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillParentMaxHeight()
            ) {
                AnimatedWallpaper(
                    wallpapers = stringArrayResource(R.array.home_wallpapers).toList(),
                    modifier = Modifier.matchParentSize(),
                    onLoadFinished = { isLoading = false },
                    gradient = Brush.verticalGradient(
                        0f to Palette.transparentPrimary,
                        1f to Palette.darkBlack
                    )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(AppSpacing.p24),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p12, Alignment.Bottom)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                append(greeting)
                                if (firstName.isNotBlank()) {
                                    val start = greeting.lastIndexOf(firstName)
                                    addStyle(
                                        style = SpanStyle(color = Palette.tertiary),
                                        start = start,
                                        end = start + firstName.length
                                    )
                                }
                            },
                            color = Palette.white,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = AppTextSizes.t20
                        )
                        Text(
                            text = stringResource(R.string.home_question),
                            color = Palette.white,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = AppTextSizes.t20
                        )
                    }
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        maxItemsInEachRow = 3,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p16),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.p16)
                    ) {
                        buttons.forEach { [icon, title, action] ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(AppShapes.b5)
                                    .background(Palette.tertiary.getTransparent())
                                    .border(AppDimensions.bw2, Palette.tertiary, AppShapes.b5)
                                    .clickable(onClick = action)
                                    .padding(AppSpacing.p8),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(AppSpacing.p8, Alignment.CenterVertically)
                            ) {
                                Icon(
                                    painter = painterResource(icon),
                                    contentDescription = null,
                                    tint = Palette.tertiary,
                                    modifier = Modifier.size(AppDimensions.ic40)
                                )
                                Text(
                                    text = title,
                                    textAlign = TextAlign.Center,
                                    color = Palette.tertiary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        repeat((3 - buttons.size % 3) % 3) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
                if (isLoading) {
                    LoadingOverlay(
                        message = stringResource(R.string.loading)
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Palette.white)
                    .padding(AppSpacing.p24)
            ) {
                Text(
                    text = stringResource(R.string.coming_soon),
                    fontSize = AppTextSizes.t20,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
    if (showFlightStatusSearch) {
        FlightStatusSearchSheet(
            onDismiss = { showFlightStatusSearch = false },
            onSearch = { flightIata, departureDate ->
                showFlightStatusSearch = false
                onFlightStatus(flightIata, departureDate)
            }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeScreenPreview() {
    IlicitanAirlinesTheme {
        HomeScreen(
            user = null,
            accountType = AccountType.GUEST,
            onRegister = {},
            onAddFlight = {},
            onSearch = {},
            onReservations = {},
            onCheckin = {},
            onBoardingPasses = {},
            onFlightStatus = { _, _ -> },
            onHelp = {}
        )
    }
}
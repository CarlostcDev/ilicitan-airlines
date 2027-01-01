package com.carlostcdev.ilicitanairlines.ui.screens.booking.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.model.enums.TravelType
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.fields.AppTextField
import com.carlostcdev.ilicitanairlines.ui.components.fields.ObjectField
import com.carlostcdev.ilicitanairlines.ui.components.fields.SelectorField
import com.carlostcdev.ilicitanairlines.ui.components.fields.SelectorFieldStyle
import com.carlostcdev.ilicitanairlines.ui.components.others.Separator
import com.carlostcdev.ilicitanairlines.ui.components.others.ShimmerPlaceholder
import com.carlostcdev.ilicitanairlines.ui.components.sheets.DateSelector
import com.carlostcdev.ilicitanairlines.ui.components.sheets.DateSelectorType
import com.carlostcdev.ilicitanairlines.ui.components.sheets.DropdownTemplate
import com.carlostcdev.ilicitanairlines.ui.components.sheets.PersistentSheetTemplate
import com.carlostcdev.ilicitanairlines.ui.components.sheets.PopupTemplate
import com.carlostcdev.ilicitanairlines.ui.components.sheets.SheetTemplate
import com.carlostcdev.ilicitanairlines.ui.components.sheets.SheetType
import com.carlostcdev.ilicitanairlines.ui.enums.SearchTab
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.booking.search.components.AirportSearchContent
import com.carlostcdev.ilicitanairlines.ui.screens.booking.search.components.GlobalMap
import com.carlostcdev.ilicitanairlines.ui.screens.booking.search.components.PassengerContent
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.extensions.formatInputDate
import com.carlostcdev.ilicitanairlines.util.rules.BookingRules
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import java.time.LocalDate

@Composable
fun SearchScreen(
    bookingViewModel: BookingViewModel,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel<SearchViewModel>(),
    onSearchFlights: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    fun searchFlights() {
        if (!viewModel.validate()) return

        with(viewModel.uiState.value) {
            bookingViewModel.setSearch(
                origin = selectedOrigin ?: return,
                destination = selectedDestination ?: return,
                outboundDate = departureDate ?: return,
                inboundDate = if (isRoundTrip) arrivalDate ?: return else null,
                travelType = selectedTravelType,
                travelClass = selectedCabinClass,
                adultPassengers = passengers,
                minorPassengers = minorPassengers
            )
        }

        onSearchFlights()
    }

    Column(modifier = modifier.fillMaxSize()) {
        PrimaryTabRow(
            selectedTabIndex = state.selectedTab.ordinal,
            containerColor = Palette.white,
            contentColor = Palette.primary
        ) {
            SearchTab.entries.forEach { tab ->
                Tab(
                    selected = state.selectedTab == tab,
                    onClick = { viewModel.onChangeTab(tab) },
                    text = { Text(stringResource(tab.tabName)) },
                    selectedContentColor = Palette.primary,
                    unselectedContentColor = Palette.dark
                )
            }
        }

        when (state.selectedTab) {
            SearchTab.ROUND_TRIP, SearchTab.ONE_WAY ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(AppSpacing.p20),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                ) {
                    ObjectField(
                        title = stringResource(R.string.origin_input_title),
                        items = state.departureAirportResponses,
                        selectedItem = state.selectedOrigin,
                        itemText = { it.locationInformation },
                        onItemSelected = {
                            if (it == null) viewModel.onOriginChange("")
                            else viewModel.onOriginSelected(it)
                        },
                        isLoading = state.departureAirportsStatus is RequestStatus.Loading,
                        errorMsg = state.originError?.let { stringResource(it, 3) }.orEmpty(),
                        rightIcon = R.drawable.ic_flight_takeoff
                    ) { items, isLoading, onSelect, onDismiss ->
                        var confirmedAirport by remember { mutableStateOf<AirportResponse?>(null) }

                        PopupTemplate(
                            title = stringResource(R.string.origin_input_title),
                            headerContentColor = Palette.white,
                            onDismiss = {
                                val airport = confirmedAirport
                                confirmedAirport = null
                                if (airport != null) onSelect(airport)
                                else onDismiss()
                            },
                            onClose = {
                                confirmedAirport = null
                                onDismiss()
                            }
                        ) { closeSheet ->
                            AirportSearchContent(
                                placeholder = stringResource(R.string.origin_input_placeholder),
                                airports = items,
                                isLoading = isLoading,
                                onAirportSelected = {
                                    confirmedAirport = it
                                    closeSheet()
                                }
                            )
                        }
                    }
                    ObjectField(
                        title = stringResource(R.string.destination_input_title),
                        items = state.arrivalAirportResponses,
                        selectedItem = state.selectedDestination,
                        itemText = { it.locationInformation },
                        onItemSelected = {
                            if (it == null) viewModel.onDestinationChange("")
                            else viewModel.onDestinationSelected(it)
                        },
                        isLoading = state.arrivalAirportsStatus is RequestStatus.Loading,
                        errorMsg = state.destinationError?.let { stringResource(it, 3) }.orEmpty(),
                        rightIcon = R.drawable.ic_flight_land,
                        clickable = state.selectedOrigin != null
                    ) { items, isLoading, onSelect, onDismiss ->
                        var confirmedAirport by remember { mutableStateOf<AirportResponse?>(null) }

                        PopupTemplate(
                            title = stringResource(R.string.destination_input_title),
                            headerContentColor = Palette.white,
                            onDismiss = {
                                val airport = confirmedAirport
                                confirmedAirport = null
                                if (airport != null) onSelect(airport)
                                else onDismiss()
                            },
                            onClose = {
                                confirmedAirport = null
                                onDismiss()
                            }
                        ) { closeSheet ->
                            AirportSearchContent(
                                placeholder = stringResource(R.string.destination_input_placeholder),
                                airports = items,
                                isLoading = isLoading,
                                onAirportSelected = {
                                    confirmedAirport = it
                                    closeSheet()
                                }
                            )
                        }
                    }
                    Separator()
                    AppTextField(
                        state = remember(state.selectedTravelType, state.departureDate, state.arrivalDate) {
                            TextFieldState(
                                initialText = listOfNotNull(state.departureDate, state.arrivalDate)
                                    .joinToString(" - ", transform = LocalDate::formatInputDate)
                            )
                        },
                        title = stringResource(
                            if (state.isRoundTrip) R.string.travel_dates_title else R.string.departure_date_title
                        ),
                        placeholder = stringResource(
                            if (state.isRoundTrip) R.string.travel_dates_title else R.string.date_sheet_single
                        ),
                        errorMsg = (state.departureError ?: state.arrivalError)?.let { stringResource(it) }.orEmpty(),
                        rightIcon = R.drawable.ic_calendar
                    ) { onDismiss ->
                        DateSelector(
                            type = if (state.isRoundTrip) DateSelectorType.DATE_RANGE else DateSelectorType.DATE,
                            label = stringResource(
                                if (state.isRoundTrip) R.string.travel_dates_title else R.string.date_sheet_single
                            ),
                            minDate = LocalDate.now(),
                            maxDate = LocalDate.now().plusMonths(BookingRules.MAX_BOOKING_MONTHS.toLong()),
                            initialDate = state.departureDate,
                            initialEndDate = state.arrivalDate,
                            onDismiss = onDismiss,
                            onConfirm = viewModel::onDatesSelected
                        )
                    }
                    AppTextField(
                        state = key(state.totalPassengers, state.selectedCabinClass) {
                            rememberTextFieldState(
                                pluralStringResource(R.plurals.passenger_summary, state.totalPassengers, state.totalPassengers,
                                    stringResource(state.selectedCabinClass.title))
                            )
                        },
                        placeholder = "",
                        rightIcon = R.drawable.ic_user,
                        writable = false
                    ) { onDismiss ->
                        SheetTemplate(
                            onDismiss = onDismiss
                        ) { closeSheet ->
                            PassengerContent(
                                passengers = state.passengers,
                                minorPassengers = state.minorPassengers,
                                selectedCabinClass = state.selectedCabinClass,
                                onAddPassenger = viewModel::onAddPassenger,
                                onRemovePassenger = viewModel::onRemovePassenger,
                                onChangeCabinClass = viewModel::onChangeCabinClassType,
                                onConfirm = closeSheet
                            )
                        }
                    }
                    AppButton(
                        label = stringResource(R.string.search_flights),
                        onClick = ::searchFlights
                    )
                }

            SearchTab.GLOBAL ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                ) {
                    GlobalMap(
                        origin = state.selectedOrigin.takeIf { state.isGlobalViewCompleted },
                        destinations = state.globalDestinations,
                        selectedDestination = state.selectedDestination.takeIf { state.isGlobalViewCompleted },
                        onDestinationSelected = viewModel::onDestinationSelected
                    )
                    PersistentSheetTemplate(
                        position = SheetType.TOP,
                        initiallyExpanded = true
                    ) { onCollapse ->
                        Column(
                            modifier = Modifier.padding(AppSpacing.p12),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                            ) {
                                val travelTypeText = stringResource(SearchTab.fromTravelType(state.selectedTravelType).tabName)
                                SelectorField(
                                    state = remember(travelTypeText) { TextFieldState(travelTypeText) },
                                    style = SelectorFieldStyle.TERTIARY
                                ) { onDismiss ->
                                    DropdownTemplate(
                                        onDismiss = onDismiss
                                    ) { closeDropdown ->
                                        TravelType.entries.forEach { travelType ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = stringResource(SearchTab.fromTravelType(travelType).tabName),
                                                        fontSize = AppTextSizes.t14,
                                                        color = if (travelType == state.selectedTravelType) Palette.primary else Palette.black
                                                    )
                                                },
                                                onClick = {
                                                    viewModel.onChangeTravelType(travelType)
                                                    closeDropdown()
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                            ObjectField(
                                title = stringResource(R.string.origin_input_title),
                                items = state.departureAirportResponses,
                                selectedItem = state.selectedOrigin,
                                itemText = { it.locationInformation },
                                onItemSelected = {
                                    if (it == null) viewModel.onOriginChange("")
                                    else viewModel.onOriginSelected(it)
                                },
                                isLoading = state.departureAirportsStatus is RequestStatus.Loading,
                                errorMsg = state.originError?.let { stringResource(it, 3) }.orEmpty(),
                                rightIcon = R.drawable.ic_flight_takeoff
                            ) { items, isLoading, onSelect, onDismiss ->
                                var confirmedAirport by remember { mutableStateOf<AirportResponse?>(null) }

                                PopupTemplate(
                                    title = stringResource(R.string.origin_input_title),
                                    headerContentColor = Palette.white,
                                    onDismiss = {
                                        val airport = confirmedAirport
                                        confirmedAirport = null
                                        if (airport != null) onSelect(airport)
                                        else onDismiss()
                                    },
                                    onClose = {
                                        confirmedAirport = null
                                        onDismiss()
                                    }
                                ) { closeSheet ->
                                    AirportSearchContent(
                                        placeholder = stringResource(R.string.origin_input_placeholder),
                                        airports = items,
                                        isLoading = isLoading,
                                        onAirportSelected = {
                                            confirmedAirport = it
                                            closeSheet()
                                        }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                            ) {
                                AppTextField(
                                    state = remember(state.selectedTravelType, state.departureDate, state.arrivalDate) {
                                        TextFieldState(
                                            initialText = listOfNotNull(state.departureDate, state.arrivalDate)
                                                .joinToString(" - ", transform = LocalDate::formatInputDate)
                                        )
                                    },
                                    title = stringResource(
                                        if (state.isRoundTrip) R.string.travel_dates_title else R.string.departure_date_title
                                    ),
                                    placeholder = stringResource(
                                        if (state.isRoundTrip) R.string.travel_dates_title else R.string.date_sheet_single
                                    ),
                                    errorMsg = (state.departureError ?: state.arrivalError)?.let { stringResource(it) }.orEmpty(),
                                    rightIcon = R.drawable.ic_calendar,
                                    modifier = Modifier.weight(if (state.isRoundTrip) 1.1f else 0.8f)
                                ) { onDismiss ->
                                    DateSelector(
                                        type = if (state.isRoundTrip) DateSelectorType.DATE_RANGE else DateSelectorType.DATE,
                                        label = stringResource(
                                            if (state.isRoundTrip) R.string.travel_dates_title else R.string.date_sheet_single
                                        ),
                                        minDate = LocalDate.now(),
                                        maxDate = LocalDate.now().plusMonths(BookingRules.MAX_BOOKING_MONTHS.toLong()),
                                        initialDate = state.departureDate,
                                        initialEndDate = state.arrivalDate,
                                        onDismiss = onDismiss,
                                        onConfirm = viewModel::onDatesSelected
                                    )
                                }
                                AppTextField(
                                    state = key(state.totalPassengers, state.selectedCabinClass) {
                                        rememberTextFieldState(
                                            pluralStringResource(R.plurals.passenger_summary, state.totalPassengers, state.totalPassengers,
                                                stringResource(state.selectedCabinClass.title))
                                        )
                                    },
                                    placeholder = "",
                                    rightIcon = R.drawable.ic_user,
                                    writable = false,
                                    modifier = Modifier.weight(1f)
                                ) { onDismiss ->
                                    SheetTemplate(
                                        onDismiss = onDismiss
                                    ) { closeSheet ->
                                        PassengerContent(
                                            passengers = state.passengers,
                                            minorPassengers = state.minorPassengers,
                                            selectedCabinClass = state.selectedCabinClass,
                                            onAddPassenger = viewModel::onAddPassenger,
                                            onRemovePassenger = viewModel::onRemovePassenger,
                                            onChangeCabinClass = viewModel::onChangeCabinClassType,
                                            onConfirm = closeSheet
                                        )
                                    }
                                }
                            }
                            AppButton(
                                label = stringResource(R.string.search_flights),
                                onClick = {
                                    if (viewModel.loadGlobalDestinations()) onCollapse()
                                },
                                enabled = state.globalDestinationsStatus !is RequestStatus.Loading
                            )
                        }
                    }

                    if (state.isSearchCompleted) {
                        PersistentSheetTemplate(
                            position = SheetType.BOTTOM,
                            initiallyExpanded = true
                        ) {
                            Column(
                                modifier = Modifier.padding(AppSpacing.p12),
                                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                            ) {
                                Box(
                                    modifier = Modifier.clip(AppShapes.b15),
                                    contentAlignment = Alignment.Center
                                ) {
                                    SubcomposeAsyncImage(
                                        model = state.selectedDestination?.cityBannerUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(100.dp),
                                        loading = {
                                            ShimmerPlaceholder(
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    )
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .background(Palette.transparentPrimary)
                                    )
                                    state.selectedDestination?.cityName?.let {
                                        Text(
                                            text = it,
                                            color = Palette.white,
                                            fontSize = AppTextSizes.t20,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                AppButton(
                                    label = stringResource(R.string.see_all),
                                    onClick = ::searchFlights
                                )
                            }
                        }
                    }
                }
        }
    }
}
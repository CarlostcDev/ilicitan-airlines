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
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.model.enums.TravelType
import com.carlostcdev.ilicitanairlines.ui.components.AirportTextField
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.AppPopup
import com.carlostcdev.ilicitanairlines.ui.components.AppSelector
import com.carlostcdev.ilicitanairlines.ui.components.AppSheet
import com.carlostcdev.ilicitanairlines.ui.components.Separator
import com.carlostcdev.ilicitanairlines.ui.components.ShimmerPlaceholder
import com.carlostcdev.ilicitanairlines.ui.components.fields.AppTextField
import com.carlostcdev.ilicitanairlines.ui.components.sheets.DateSelector
import com.carlostcdev.ilicitanairlines.ui.components.sheets.enums.DateSelectorType
import com.carlostcdev.ilicitanairlines.ui.enums.SearchTab
import com.carlostcdev.ilicitanairlines.ui.enums.SheetType
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingViewModel
import com.carlostcdev.ilicitanairlines.ui.screens.booking.search.components.GlobalMap
import com.carlostcdev.ilicitanairlines.ui.screens.booking.search.components.PassengerOptions
import com.carlostcdev.ilicitanairlines.ui.screens.booking.search.components.TravelDatesPicker
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun SearchScreen(
    bookingViewModel: BookingViewModel,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel<SearchViewModel>(),
    onSearchFlights: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val tabs = stringArrayResource(R.array.search_tabs)

    val searchFlights: () -> Unit = search@{
        if (!viewModel.validate()) return@search
        val current = viewModel.uiState.value
        val origin = current.selectedOrigin ?: return@search
        val destination = current.selectedDestination ?: return@search
        val departureDate = current.departureDate ?: return@search
        val arrivalDate = if (current.isRoundTrip) current.arrivalDate ?: return@search else null

        bookingViewModel.setSearch(
            origin = origin,
            destination = destination,
            outboundDate = departureDate,
            inboundDate = arrivalDate,
            travelType = current.selectedTravelType,
            travelClass = current.selectedCabinClass,
            adultPassengers = current.passengers,
            minorPassengers = current.minorPassengers
        )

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
                    text = { Text(tabs[tab.ordinal]) },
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
                    AirportTextField(
                        title = stringResource(R.string.origin_input_title),
                        value = state.origin,
                        onValueChange = viewModel::onOriginChange,
                        onAirportSelected = viewModel::onOriginSelected,
                        isLoadingAirports = state.departureAirportsStatus is RequestStatus.Loading,
                        placeholder = stringResource(R.string.origin_input_placeholder),
                        searchLabel = stringResource(R.string.origin_input_title),
                        errorMsg = state.originError?.let { stringResource(it, 3) }.orEmpty(),
                        icon = R.drawable.ic_flight_takeoff,
                        selectedAirportResponse = state.selectedOrigin,
                        airportResponses = state.departureAirportResponses
                    )
                    AirportTextField(
                        title = stringResource(R.string.destination_input_title),
                        value = state.destination,
                        placeholder = stringResource(R.string.destination_input_placeholder),
                        errorMsg = state.destinationError?.let { stringResource(it, 3) }.orEmpty(),
                        icon = R.drawable.ic_flight_land,
                        searchLabel = stringResource(R.string.destination_input_title),
                        onValueChange = viewModel::onDestinationChange,
                        onAirportSelected = viewModel::onDestinationSelected,
                        isLoadingAirports = state.arrivalAirportsStatus is RequestStatus.Loading,
                        writable = state.selectedOrigin != null,
                        selectedAirportResponse = state.selectedDestination,
                        airportResponses = state.arrivalAirportResponses
                    )
                    Separator()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                    ) {
                        val stateField = rememberTextFieldState()
                        val formatter = remember { DateTimeFormatter.ofPattern("dd/MM/uuuu") }
                        when (state.selectedTravelType) {
                            TravelType.ROUND_TRIP -> {
                                AppTextField(
                                    state = stateField,
                                    title = "Fechas del viaje",
                                    placeholder = "Selecciona las fechas",
                                    rightIcon = R.drawable.ic_calendar,
                                    modifier = Modifier.weight(1f)
                                ) { onDismiss ->
                                    DateSelector(
                                        type = DateSelectorType.DATE_RANGE,
                                        minDate = LocalDate.now(),
                                        maxDate = LocalDate.now().plusMonths(12),
                                        initialDate = state.departureDate,
                                        initialEndDate = state.arrivalDate,
                                        minRangeDays = 1,
                                        maxRangeDays = LocalDate.now().let { (it.plusMonths(12).toEpochDay() - it.toEpochDay() + 1).toInt() },
                                        onDismiss = onDismiss
                                    ) { start, end ->
                                        if (end != null) {
                                            viewModel.onDatesSelected(start, end)
                                            stateField.setTextAndPlaceCursorAtEnd(
                                                "${start.format(formatter)} - ${end.format(formatter)}"
                                            )
                                        }
                                    }
                                }
                            }
                            TravelType.ONE_WAY -> {
                                AppTextField(
                                    state = stateField,
                                    title = "Fechas del viaje",
                                    placeholder = "Selecciona las fechas",
                                    rightIcon = R.drawable.ic_calendar,
                                    modifier = Modifier.weight(1f)
                                ) { onDismiss ->
                                    DateSelector(
                                        type = DateSelectorType.DATE,
                                        minDate = LocalDate.now(),
                                        maxDate = LocalDate.now().plusMonths(12),
                                        initialDate = state.departureDate,
                                        onDismiss = onDismiss
                                    ) { start, _ ->
                                        viewModel.onDatesSelected(start, null)
                                        stateField.setTextAndPlaceCursorAtEnd(start.format(formatter))
                                    }
                                }
                            }
                        }
                        AppPopup(
                            count = state.totalPassengers,
                            hasChanged = state.selectedCabinClass != CabinClassType.ECONOMY || state.totalPassengers > 1
                        ) { onDismiss ->
                            PassengerOptions(
                                passengers = state.passengers,
                                minorPassengers = state.minorPassengers,
                                selectedCabinClass = state.selectedCabinClass,
                                onAddPassenger = viewModel::onAddPassenger,
                                onRemovePassenger = viewModel::onRemovePassenger,
                                onChangeCabinClass = viewModel::onChangeCabinClassType,
                                onConfirm = onDismiss
                            )
                        }
                    }
                    AppButton(
                        label = stringResource(R.string.search_flights),
                        onClick = searchFlights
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
                    AppSheet(
                        position = SheetType.TOP,
                        initiallyExpanded = true
                    ) { onCollapse ->
                        Column(
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                            ) {
                                AppSelector(
                                    options = TravelType.entries,
                                    selectedOption = state.selectedTravelType,
                                    onOptionSelected = viewModel::onChangeTravelType,
                                    optionLabel = { tabs[it.index] }
                                )
                            }
                            AirportTextField(
                                title = stringResource(R.string.origin_input_title),
                                value = state.origin,
                                onValueChange = viewModel::onOriginChange,
                                onAirportSelected = viewModel::onOriginSelected,
                                isLoadingAirports = state.departureAirportsStatus is RequestStatus.Loading,
                                placeholder = stringResource(R.string.origin_input_placeholder),
                                searchLabel = stringResource(R.string.origin_input_title),
                                errorMsg = state.originError?.let { stringResource(it, 3) }.orEmpty(),
                                icon = R.drawable.ic_flight_takeoff,
                                selectedAirportResponse = state.selectedOrigin,
                                airportResponses = state.departureAirportResponses
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                            ) {
                                TravelDatesPicker(
                                    travelType = state.selectedTravelType,
                                    departureDate = state.departureDate,
                                    arrivalDate = state.arrivalDate,
                                    onDatesSelected = viewModel::onDatesSelected,
                                    departureError = state.departureError?.let { stringResource(it) }.orEmpty(),
                                    arrivalError = state.arrivalError?.let { stringResource(it) }.orEmpty(),
                                    modifier = Modifier.weight(1f)
                                )
                                AppPopup(
                                    count = state.totalPassengers
                                ) { onDismiss ->
                                    PassengerOptions(
                                        passengers = state.passengers,
                                        minorPassengers = state.minorPassengers,
                                        selectedCabinClass = state.selectedCabinClass,
                                        onAddPassenger = viewModel::onAddPassenger,
                                        onRemovePassenger = viewModel::onRemovePassenger,
                                        onChangeCabinClass = viewModel::onChangeCabinClassType,
                                        onConfirm = onDismiss
                                    )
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
                        AppSheet(
                            position = SheetType.BOTTOM,
                            initiallyExpanded = true
                        ) {
                            Column(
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
                                            .height(100.dp)
                                            .clip(AppShapes.b15),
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
                                    onClick = searchFlights,
                                    enabled = state.isSearchCompleted
                                )
                            }
                        }
                    }
                }
        }
    }
}
package com.carlostcdev.ilicitanairlines.ui.screens.booking.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.AirportTextField
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.AppPopup
import com.carlostcdev.ilicitanairlines.ui.components.AppSelector
import com.carlostcdev.ilicitanairlines.ui.components.AppSheet
import com.carlostcdev.ilicitanairlines.ui.components.DatePicker
import com.carlostcdev.ilicitanairlines.ui.components.DateRangePicker
import com.carlostcdev.ilicitanairlines.ui.components.GlobalMap
import com.carlostcdev.ilicitanairlines.ui.components.Separator
import com.carlostcdev.ilicitanairlines.ui.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.ui.enums.SheetType
import com.carlostcdev.ilicitanairlines.ui.enums.TravelType
import com.carlostcdev.ilicitanairlines.ui.navigation.Flights
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingViewModel
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun SearchScreen(
    bookingViewModel: BookingViewModel,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel<SearchViewModel>(),
    onSearchFlights: (Flights) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val tabs: List<String> = stringArrayResource(R.array.search_tabs).toList()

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
            passengers = current.passengers
        )

        onSearchFlights(Flights())
    }

    Column(modifier = modifier.fillMaxSize()) {
        PrimaryTabRow(
            selectedTabIndex = state.selectedTab,
            containerColor = Palette.white,
            contentColor = Palette.primary
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = state.selectedTab == index,
                    onClick = { viewModel.onChangeTab(index) },
                    text = { Text(title) },
                    selectedContentColor = Palette.primary,
                    unselectedContentColor = Palette.dark
                )
            }
        }

        when (state.selectedTab) {
            0, 1 ->
                Column(
                    modifier = modifier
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
                        if (state.isRoundTrip) {
                            DateRangePicker(
                                modifier = Modifier.weight(1f),
                                startTitle = stringResource(R.string.departure_date_title),
                                endTitle = stringResource(R.string.return_date_title),
                                startDate = state.departureDate,
                                endDate = state.arrivalDate,
                                onDatesSelected = viewModel::onDatesSelected,
                                startError = state.departureError?.let { stringResource(it) }.orEmpty(),
                                endError = state.arrivalError?.let { stringResource(it) }.orEmpty(),
                                maxBookingMonths = 12
                            )
                        } else if (state.isOneWay) {
                            DatePicker(
                                modifier = Modifier.weight(1f),
                                title = stringResource(R.string.departure_date_title),
                                date = state.departureDate,
                                onDateSelected = viewModel::onDateSelected,
                                errorMsg = state.departureError?.let { stringResource(it) }.orEmpty(),
                                maxBookingMonths = 12
                            )
                        }
                        AppPopup(
                            count = state.passengers
                        ) {
                            Column(
                                modifier = Modifier.padding(AppSpacing.p12)
                            ) {
                                Text(
                                    text = "Pasajeros",
                                    fontSize = AppTextSizes.t20,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Palette.dark
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Adulto"
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_minus),
                                            contentDescription = "Quitar adulto",
                                            modifier = Modifier
                                                .size(AppDimensions.ic24)
                                                .clip(CircleShape)
                                                .background(if (state.passengers > 1) Palette.primary else Palette.lightGray)
                                                .clickable(
                                                    enabled = state.passengers > 1,
                                                    onClick = viewModel::onRemovePassenger
                                                )
                                                .padding(AppSpacing.p2),
                                            tint = if (state.passengers > 1) Palette.white else Palette.gray
                                        )
                                        Text(
                                            text = "${state.passengers}"
                                        )
                                        Icon(
                                            painter = painterResource(R.drawable.ic_plus),
                                            contentDescription = "Añadir adulto",
                                            modifier = Modifier
                                                .size(AppDimensions.ic24)
                                                .clip(CircleShape)
                                                .background(if (state.passengers < 8) Palette.primary else Palette.lightGray)
                                                .clickable(
                                                    enabled = state.passengers < 8,
                                                    onClick = viewModel::onAddPassenger
                                                )
                                                .padding(AppSpacing.p2),
                                            tint = if (state.passengers < 8) Palette.white else Palette.gray
                                        )
                                    }
                                }
                            }
                            Separator()
                            Column(

                            ) {

                            }
                        }
                    }
                    AppButton(
                        label = stringResource(R.string.search_flights),
                        onClick = searchFlights
                    )
                }
            2 ->
                Box(
                    modifier = modifier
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
                    ) {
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
                                    optionLabel = { stringArrayResource(R.array.search_tabs)[it.index] }
                                )
                                AppSelector(
                                    options = CabinClassType.entries,
                                    selectedOption = state.selectedCabinClass,
                                    onOptionSelected = viewModel::onChangeCabinClassType,
                                    optionLabel = { stringArrayResource(R.array.cabin_classes)[it.index] }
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
                            if (state.isRoundTrip) {
                                DateRangePicker(
                                    startTitle = stringResource(R.string.departure_date_title),
                                    endTitle = stringResource(R.string.return_date_title),
                                    startDate = state.departureDate,
                                    endDate = state.arrivalDate,
                                    onDatesSelected = viewModel::onDatesSelected,
                                    startError = state.departureError?.let { stringResource(it) }.orEmpty(),
                                    endError = state.arrivalError?.let { stringResource(it) }.orEmpty(),
                                    maxBookingMonths = 12
                                )
                            } else if (state.isOneWay) {
                                DatePicker(
                                    title = stringResource(R.string.departure_date_title),
                                    date = state.departureDate,
                                    onDateSelected = viewModel::onDateSelected,
                                    errorMsg = state.departureError?.let { stringResource(it) }.orEmpty(),
                                    maxBookingMonths = 12
                                )
                            }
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
                                    AsyncImage(
                                        model = state.selectedDestination?.cityBannerUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = 100.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .background(Palette.transparentGreen)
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
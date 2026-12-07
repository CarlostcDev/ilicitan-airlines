package com.carlostcdev.ilicitanairlines.ui.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.AirportTextField
import com.carlostcdev.ilicitanairlines.ui.components.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.DatePicker
import com.carlostcdev.ilicitanairlines.ui.components.DateRangePicker
import com.carlostcdev.ilicitanairlines.ui.components.GlobalMap
import com.carlostcdev.ilicitanairlines.ui.components.Separator
import com.carlostcdev.ilicitanairlines.ui.enums.AppButtonType
import com.carlostcdev.ilicitanairlines.ui.navigation.Flights
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import kotlinx.coroutines.launch

@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel<SearchViewModel>(),
    onSearchFlights: (Flights) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val tabs: List<String> = stringArrayResource(R.array.search_tabs).toList()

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
                    unselectedContentColor = Palette.darkGray
                )
            }
        }

        when (state.selectedTab) {
            0, 1 -> FlightSearchContent(
                state = state,
                viewModel = viewModel,
                onSearchFlights = onSearchFlights,
                isRoundTrip = state.selectedTab == 0
            )
            2 -> GlobalViewContent(
                state = state,
                viewModel = viewModel
            )
        }
    }
}

@Composable
private fun FlightSearchContent(
    state: SearchUiState,
    viewModel: SearchViewModel,
    onSearchFlights: (Flights) -> Unit,
    isRoundTrip: Boolean,
    modifier: Modifier = Modifier
) {
    val departureAirports = (state.departureAirportsStatus as? RequestStatus.Success)?.data.orEmpty()
    val arrivalAirports = (state.arrivalAirportsStatus as? RequestStatus.Success)?.data.orEmpty()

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
            errorMsg = state.originError?.let { stringResource(it, 3) }.orEmpty(),
            icon = R.drawable.ic_flight_takeoff,
            selectedAirport = state.selectedOrigin,
            airports = departureAirports
        )
        AirportTextField(
            title = stringResource(R.string.destination_input_title),
            value = state.destination,
            placeholder = stringResource(R.string.destination_input_placeholder),
            errorMsg = state.destinationError?.let { stringResource(it, 3) }.orEmpty(),
            icon = R.drawable.ic_flight_land,
            onValueChange = viewModel::onDestinationChange,
            onAirportSelected = viewModel::onDestinationSelected,
            isLoadingAirports = state.arrivalAirportsStatus is RequestStatus.Loading,
            writable = state.selectedOrigin != null,
            selectedAirport = state.selectedDestination,
            airports = arrivalAirports
        )
        Separator()
        if (isRoundTrip) {
            DateRangePicker(
                startDate = state.departureDate,
                endDate = state.arrivalDate,
                onDatesSelected = viewModel::onDatesSelected,
                startError = state.departureError?.let { stringResource(it) }.orEmpty(),
                endError = state.arrivalError?.let { stringResource(it) }.orEmpty(),
                maxBookingMonths = 12
            )
        } else {
            DatePicker(
                date = state.departureDate,
                onDateSelected = viewModel::onDateSelected,
                errorMsg = state.departureError?.let { stringResource(it) }.orEmpty(),
                maxBookingMonths = 12
            )
        }
        AppButton(
            label = stringResource(R.string.search_flights),
            onClick = {
                if (viewModel.validate(isRoundTrip)) {
                    val origin = state.selectedOrigin ?: return@AppButton
                    val destination = state.selectedDestination ?: return@AppButton
                    val departureDate = state.departureDate ?: return@AppButton
                    val arrivalDate = if (isRoundTrip) state.arrivalDate ?: return@AppButton else null

                    onSearchFlights(
                        Flights(
                            originAirport = origin,
                            destinationAirport = destination,
                            startDate = departureDate,
                            endDate = arrivalDate
                        )
                    )
                }
            },
            buttonType = AppButtonType.PRIMARY
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GlobalViewContent(
    state: SearchUiState,
    viewModel: SearchViewModel,
    modifier: Modifier = Modifier
) {
    val departureAirports = (state.departureAirportsStatus as? RequestStatus.Success)?.data.orEmpty()
    val arrivalAirports = (state.arrivalAirportsStatus as? RequestStatus.Success)?.data.orEmpty()
    var selectedDestinationId by remember(state.selectedOrigin?.id) { mutableStateOf<Long?>(null) }
    val selectedDestination = arrivalAirports.find { it.id == selectedDestinationId }
    val scaffoldState = rememberBottomSheetScaffoldState()
    val scope = rememberCoroutineScope()

    BottomSheetScaffold(
        modifier = modifier.fillMaxSize(),
        scaffoldState = scaffoldState,
        sheetPeekHeight = 34.dp,
        sheetContainerColor = Palette.transparent,
        sheetShadowElevation = 0.dp,
        sheetShape = RectangleShape,
        sheetDragHandle = null,
        sheetContent = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        scope.launch {
                            if (scaffoldState.bottomSheetState.currentValue == SheetValue.Expanded) scaffoldState.bottomSheetState.partialExpand()
                            else scaffoldState.bottomSheetState.expand()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 48.dp, height = 4.dp)
                        .background(Palette.lightGray, CircleShape)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .background(Palette.white)
                    .padding(AppSpacing.p12)
            ) {
                AirportTextField(
                    title = stringResource(R.string.origin_input_title),
                    value = state.origin,
                    onValueChange = viewModel::onOriginChange,
                    onAirportSelected = viewModel::onOriginSelected,
                    isLoadingAirports = state.departureAirportsStatus is RequestStatus.Loading,
                    placeholder = stringResource(R.string.origin_input_placeholder),
                    errorMsg = state.originError?.let { stringResource(it, 3) }.orEmpty(),
                    icon = R.drawable.ic_flight_takeoff,
                    selectedAirport = state.selectedOrigin,
                    airports = departureAirports
                )
            }
        }
    ) {
        GlobalMap(
            origin = state.selectedOrigin,
            destinations = arrivalAirports,
            selectedDestination = selectedDestination,
            onDestinationSelected = { selectedDestinationId = it.id },
            modifier = Modifier.fillMaxSize()
        )
    }
}
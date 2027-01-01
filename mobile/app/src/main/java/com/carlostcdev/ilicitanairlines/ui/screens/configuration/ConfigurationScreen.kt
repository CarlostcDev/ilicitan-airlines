package com.carlostcdev.ilicitanairlines.ui.screens.configuration

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.model.enums.MeasurementType
import com.carlostcdev.ilicitanairlines.model.enums.TimeFormatType
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.fields.ObjectField
import com.carlostcdev.ilicitanairlines.ui.components.fields.SelectorField
import com.carlostcdev.ilicitanairlines.ui.components.others.Separator
import com.carlostcdev.ilicitanairlines.ui.components.sheets.DropdownTemplate
import com.carlostcdev.ilicitanairlines.ui.components.sheets.PopupTemplate
import com.carlostcdev.ilicitanairlines.ui.screens.booking.search.components.AirportSearchContent
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus

@Composable
fun ConfigurationScreen(
    viewModel: ConfigurationViewModel,
    isLogged: Boolean,
    onLogin: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    isBusy: Boolean = false
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val configuration = state.configuration
    val airportError = state.airportsStatus as? RequestStatus.Error

    LaunchedEffect(Unit) {
        viewModel.loadAirports()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Palette.white)
            .verticalScroll(rememberScrollState())
            .padding(AppSpacing.p16),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p16)
    ) {
        Text(
            text = stringResource(R.string.settings_travel),
            fontSize = AppTextSizes.t18,
            fontWeight = FontWeight.Bold,
            color = Palette.secondary
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            ObjectField(
                title = stringResource(R.string.settings_airport),
                items = state.airports,
                selectedItem = state.selectedAirport,
                itemText = { it.locationInformation },
                onItemSelected = viewModel::onChangeAirport,
                isLoading = state.isLoading,
                errorMsg = airportError?.let { stringResource(it.messageRes) }.orEmpty(),
                rightIcon = R.drawable.ic_flight_takeoff
            ) { items, isLoading, onSelect, onDismiss ->
                var confirmedAirport by remember { mutableStateOf<AirportResponse?>(null) }

                PopupTemplate(
                    title = stringResource(R.string.settings_airport),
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

            val cabinClassText = stringResource(configuration.cabinClass.title)
            SelectorField(
                state = remember(cabinClassText) { TextFieldState(cabinClassText) },
                title = stringResource(R.string.settings_cabin_class),
                leftIcon = R.drawable.ic_cabin_class
            ) { onDismiss ->
                DropdownTemplate(onDismiss = onDismiss) { closeDropdown ->
                    CabinClassType.entries.forEach { cabinClass ->
                        val selected = cabinClass == configuration.cabinClass

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(cabinClass.title),
                                    fontSize = AppTextSizes.t16,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (selected) Palette.primary else Palette.black
                                )
                            },
                            trailingIcon = {
                                if (selected) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_check),
                                        contentDescription = null,
                                        tint = Palette.primary
                                    )
                                }
                            },
                            onClick = {
                                viewModel.onChangeCabinClass(cabinClass)
                                closeDropdown()
                            }
                        )
                    }
                }
            }
        }

        Separator()

        Text(
            text = stringResource(R.string.settings_formats),
            fontSize = AppTextSizes.t18,
            fontWeight = FontWeight.Bold,
            color = Palette.secondary
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            val timeFormatText = stringResource(configuration.timeFormat.title)
            SelectorField(
                state = remember(timeFormatText) { TextFieldState(timeFormatText) },
                title = stringResource(R.string.settings_time_format)
            ) { onDismiss ->
                DropdownTemplate(onDismiss = onDismiss) { closeDropdown ->
                    TimeFormatType.entries.forEach { format ->
                        val selected = format == configuration.timeFormat

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(format.title),
                                    fontSize = AppTextSizes.t16,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (selected) Palette.primary else Palette.black
                                )
                            },
                            trailingIcon = {
                                if (selected) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_check),
                                        contentDescription = null,
                                        tint = Palette.primary
                                    )
                                }
                            },
                            onClick = {
                                viewModel.onChangeTimeFormat(format)
                                closeDropdown()
                            }
                        )
                    }
                }
            }

            val measurementText = stringResource(configuration.measurement.title)
            SelectorField(
                state = remember(measurementText) { TextFieldState(measurementText) },
                title = stringResource(R.string.settings_measurement)
            ) { onDismiss ->
                DropdownTemplate(onDismiss = onDismiss) { closeDropdown ->
                    MeasurementType.entries.forEach { measurement ->
                        val selected = measurement == configuration.measurement

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(measurement.title),
                                    fontSize = AppTextSizes.t16,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (selected) Palette.primary else Palette.black
                                )
                            },
                            trailingIcon = {
                                if (selected) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_check),
                                        contentDescription = null,
                                        tint = Palette.primary
                                    )
                                }
                            },
                            onClick = {
                                viewModel.onChangeMeasurement(measurement)
                                closeDropdown()
                            }
                        )
                    }
                }
            }
        }

        Separator()

        AppButton(
            label = stringResource(if (isLogged) R.string.logout else R.string.login),
            onClick = if (isLogged) onLogout else onLogin,
            leftIcon = if (isLogged) R.drawable.ic_logout else R.drawable.ic_user,
            enabled = !isBusy
        )
    }
}
package com.carlostcdev.ilicitanairlines.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.ui.enums.TextFieldIconPosition
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun AirportTextField(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    errorMsg: String = "",
    @DrawableRes icon: Int? = null,
    writable: Boolean = true,
    searchLabel: String,
    action: KeyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Next
    ),
    airportResponses: List<AirportResponse> = emptyList(),
    onAirportSelected: ((AirportResponse) -> Unit)? = null,
    isLoadingAirports: Boolean = false,
    selectedAirportResponse: AirportResponse? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focusManager = LocalFocusManager.current
    val isFocused by interactionSource.collectIsFocusedAsState()
    val fieldState = rememberTextFieldState(initialText = value)
    val currentValue by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    var selectedAirportText by rememberSaveable { mutableStateOf<String?>(null) }
    var showOptions by remember { mutableStateOf(false) }
    val isAirportSelected = selectedAirportResponse != null || (selectedAirportText != null && selectedAirportText == value)
    val airportMode = onAirportSelected != null || airportResponses.isNotEmpty() || isLoadingAirports || isAirportSelected
    val isActive = isFocused || showOptions || value.isNotBlank()
    val isError = errorMsg.isNotBlank()

    LaunchedEffect(value) {
        if (fieldState.text.toString() != value) {
            fieldState.setTextAndPlaceCursorAtEnd(value)
        }
        if (selectedAirportText != value) selectedAirportText = null
    }

    LaunchedEffect(fieldState, airportMode, writable) {
        if (!airportMode && writable) {
            snapshotFlow { fieldState.text.toString() }.collect {
                if (it != currentValue) currentOnValueChange(it)
            }
        }
    }

    LaunchedEffect(writable, airportMode, isAirportSelected) {
        if (!writable || !airportMode || isAirportSelected) showOptions = false
    }

    val iconColor = when {
        isError -> Palette.error
        isActive -> Palette.primary
        else -> Palette.darkGray
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                state = fieldState,
                modifier = Modifier.fillMaxWidth(),
                interactionSource = interactionSource,
                labelPosition = TextFieldLabelPosition.Inside(),
                label = {
                    Text(
                        text = title,
                        fontSize = AppTextSizes.t14
                    )
                },
                trailingIcon = {
                    if (value.isNotBlank()) {
                        IconButton(
                            onClick = {
                                selectedAirportText = null
                                onValueChange("")
                                showOptions = false
                            },
                            enabled = writable,
                            modifier = Modifier.size(AppDimensions.ic18),
                            shape = CircleShape,
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = iconColor,
                                contentColor = Palette.white
                            )
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = stringResource(R.string.delete),
                                modifier = Modifier.size(AppDimensions.ic18)
                            )
                        }
                    } else if (icon != null) {
                        Icon(
                            painter = painterResource(icon),
                            contentDescription = null,
                            tint = iconColor,
                            modifier = Modifier.size(AppDimensions.ic24)
                        )
                    }
                },
                readOnly = !writable || airportMode,
                lineLimits = TextFieldLineLimits.SingleLine,
                isError = isError,
                shape = AppShapes.b5,
                keyboardOptions = action,
                textStyle = LocalTextStyle.current.copy(
                    fontSize = AppTextSizes.t16,
                    fontWeight = FontWeight.Normal
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Palette.white,
                    unfocusedContainerColor = if (isActive) Palette.white else Palette.lightGray,
                    disabledContainerColor = Palette.lightGray,
                    errorContainerColor = Palette.white,
                    focusedTextColor = Palette.black,
                    unfocusedTextColor = Palette.black,
                    errorTextColor = Palette.black,
                    focusedLabelColor = Palette.primary,
                    unfocusedLabelColor = if (isActive) Palette.primary else Palette.darkGray,
                    errorLabelColor = Palette.error,
                    focusedBorderColor = Palette.primary,
                    unfocusedBorderColor = if (isActive) Palette.primary else Palette.transparent,
                    disabledBorderColor = Palette.transparent,
                    errorBorderColor = Palette.error,
                    cursorColor = Palette.primary,
                    errorCursorColor = Palette.error
                )
            )
            if (airportMode && !isAirportSelected) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(end = if (value.isNotBlank()) AppSpacing.p48 else AppSpacing.p0)
                        .clip(AppShapes.b5)
                        .clickable(
                            enabled = writable,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            focusManager.clearFocus()
                            showOptions = true
                        }
                )
            }
        }
        if (isError) {
            Text(
                text = errorMsg,
                color = Palette.error
            )
        }
    }

    if (showOptions && airportMode && writable && !isAirportSelected) {
        AirportSearchDialog(
            placeholder = placeholder,
            airportResponses = airportResponses,
            isLoadingAirports = isLoadingAirports,
            searchLabel = searchLabel,
            onDismiss = { showOptions = false },
            onAirportSelected = { airport ->
                if (onAirportSelected != null) onAirportSelected(airport)
                else {
                    selectedAirportText = airport.locationInformation
                    onValueChange(airport.locationInformation)
                }
                showOptions = false
            }
        )
    }
}

@Composable
private fun AirportSearchDialog(
    placeholder: String,
    airportResponses: List<AirportResponse>,
    isLoadingAirports: Boolean,
    searchLabel: String,
    onDismiss: () -> Unit,
    onAirportSelected: (AirportResponse) -> Unit
) {
    val searchState = rememberTextFieldState()
    val query = searchState.text.toString()
    val filteredAirports = remember(airportResponses, query) {
        airportResponses.filter {
            it.iataCode.contains(query, ignoreCase = true) ||
                    it.cityName.contains(query, ignoreCase = true) ||
                    it.airportName.contains(query, ignoreCase = true)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false,
            dismissOnBackPress = false,
            decorFitsSystemWindows = false
        )
    ) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect { window?.setDimAmount(0f) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Palette.transparentBlack)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.safeDrawing)
                    .align(Alignment.TopCenter)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .clip(RoundedCornerShape(topStart = AppSpacing.p24, topEnd = AppSpacing.p24))
                    .background(Palette.white),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = AppSpacing.p12)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p10),
                        modifier = Modifier.padding(vertical = AppSpacing.p8)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = stringResource(R.string.close),
                            modifier = Modifier
                                .size(AppDimensions.ic40)
                                .clickable { onDismiss() },
                            tint = Palette.dark
                        )
                        Text(
                            text = searchLabel,
                            maxLines = 1,
                            fontSize = AppTextSizes.t20,
                            color = Palette.secondaryBlack,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    TextField(
                        state = searchState,
                        title = stringResource(R.string.search_airport),
                        placeholder = placeholder,
                        icon = R.drawable.ic_search,
                        iconPosition = TextFieldIconPosition.LEFT,
                        autoFocus = true,
                        action = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Search
                        )
                    )
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        shape = AppShapes.b5,
                        color = Palette.white
                    ) {
                        when {
                            isLoadingAirports -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(AppSpacing.p12),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(AppDimensions.s20),
                                        color = Palette.primary,
                                        strokeWidth = AppDimensions.bw2
                                    )
                                    Text(
                                        text = stringResource(R.string.list_loading, stringResource(R.string.airports)),
                                        color = Palette.black,
                                        fontSize = AppTextSizes.t14
                                    )
                                }
                            }

                            filteredAirports.isEmpty() -> {
                                Text(
                                    text = stringResource(R.string.list_empty, stringResource(R.string.airports)),
                                    color = Palette.black,
                                    fontSize = AppTextSizes.t14,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(AppSpacing.p12)
                                )
                            }

                            else -> {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(vertical = AppSpacing.p12)
                                ) {
                                    itemsIndexed(filteredAirports) { index, airport ->
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(AppShapes.b5)
                                                .clickable { onAirportSelected(airport) }
                                                .padding(
                                                    horizontal = AppSpacing.p8,
                                                    vertical = AppSpacing.p8
                                                )
                                        ) {
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                                            ) {
                                                Text(
                                                    text = highlightText(airport.locationInformation, query),
                                                    color = Palette.dark,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    fontSize = AppTextSizes.t14,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Text(
                                                    text = highlightText(airport.airportName, query),
                                                    color = Palette.black,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = airport.iataCode,
                                                color = Palette.primary,
                                                maxLines = 1,
                                                fontSize = AppTextSizes.t16,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        if (index != filteredAirports.lastIndex) Separator()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun highlightText(text: String, query: String): AnnotatedString = buildAnnotatedString {
    append(text)
    if (query.length >= 2) {
        var index = text.indexOf(query, ignoreCase = true)
        while (index >= 0) {
            addStyle(
                style = SpanStyle(color = Palette.primary, fontWeight = FontWeight.Bold),
                start = index,
                end = index + query.length
            )
            index = text.indexOf(query, startIndex = index + query.length, ignoreCase = true)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AirportTextFieldPreview() {
    IlicitanAirlinesTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p20),
            modifier = Modifier.padding(AppSpacing.p16)
        ) {
            AirportTextField(
                title = stringResource(R.string.origin_input_title),
                value = "",
                onValueChange = {},
                searchLabel = "",
                placeholder = stringResource(R.string.origin_input_placeholder),
                icon = R.drawable.ic_flight_takeoff
            )
            AirportTextField(
                title = stringResource(R.string.origin_input_title),
                value = "HND",
                onValueChange = {},
                searchLabel = "",
                placeholder = stringResource(R.string.origin_input_placeholder),
                icon = R.drawable.ic_flight_takeoff
            )
            AirportTextField(
                title = stringResource(R.string.origin_input_title),
                value = "HND",
                onValueChange = {},
                searchLabel = "",
                placeholder = stringResource(R.string.origin_input_placeholder),
                errorMsg = stringResource(R.string.input_error_same),
                icon = R.drawable.ic_flight_takeoff
            )
        }
    }
}
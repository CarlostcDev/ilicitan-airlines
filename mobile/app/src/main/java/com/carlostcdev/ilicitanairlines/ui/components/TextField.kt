package com.carlostcdev.ilicitanairlines.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.Airport
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun TextField(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    errorMsg: String = "",
    @DrawableRes icon: Int? = null,
    writable: Boolean = true,
    action: KeyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Next
    ),
    airports: List<Airport> = emptyList(),
    onAirportSelected: ((Airport) -> Unit)? = null,
    isLoadingAirports: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val showBorder = isFocused || value.isNotBlank() || errorMsg.isNotBlank()
    val airportMode = onAirportSelected != null || airports.isNotEmpty() || isLoadingAirports
    var showOptions by remember { mutableStateOf(false) }
    val expanded = airportMode && showOptions && (isFocused || !writable)

    LaunchedEffect(isFocused, writable, airportMode) {
        if (!airportMode) showOptions = false
        else if (writable) showOptions = isFocused
    }

    val titleColor = when {
        errorMsg.isNotBlank() -> Palette.error
        value.isNotBlank() -> Palette.primary
        else -> Palette.black
    }

    val iconColor = when {
        errorMsg.isNotBlank() -> Palette.error
        isFocused || value.isNotBlank() -> Palette.primary
        else -> Palette.blackGray
    }

    val borderColor = when {
        errorMsg.isNotBlank() -> Palette.error
        isFocused || value.isNotBlank() -> Palette.primary
        else -> Color.Transparent
    }

    val fieldContent: @Composable (Modifier) -> Unit = { fieldModifier ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (airportMode) Modifier.padding(bottom = AppSpacing.p4) else Modifier)
                .then(if (showBorder) Modifier.border(AppDimensions.primaryBorderWidth, borderColor, AppShapes.b5) else Modifier)
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = {
                    onValueChange(it)
                    if (airportMode) showOptions = true
                },
                modifier = fieldModifier.fillMaxWidth(),
                interactionSource = interactionSource,
                placeholder = { Text(placeholder) },
                trailingIcon = if (icon != null) { {
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier.size(AppDimensions.ic24)
                    )
                } } else null,
                readOnly = !writable,
                singleLine = true,
                isError = errorMsg.isNotBlank(),
                shape = AppShapes.b5,
                keyboardOptions = action,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Palette.lightGray,
                    unfocusedContainerColor = Palette.lightGray,
                    disabledContainerColor = Palette.lightGray,
                    errorContainerColor = Palette.lightGray,
                    focusedTextColor = Palette.black,
                    unfocusedTextColor = Palette.black,
                    errorTextColor = Palette.black,
                    focusedPlaceholderColor = Palette.darkGray,
                    unfocusedPlaceholderColor = Palette.darkGray,
                    errorPlaceholderColor = Palette.darkGray,
                    focusedBorderColor = Palette.transparent,
                    unfocusedBorderColor = Palette.transparent,
                    disabledBorderColor = Palette.transparent,
                    errorBorderColor = Palette.transparent,
                    cursorColor = Palette.primary,
                    errorCursorColor = Palette.error
                )
            )
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
    ) {
        Text(
            text = title,
            color = titleColor
        )
        if (airportMode) {
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { showOptions = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                fieldContent(
                    Modifier.menuAnchor(
                        type = if (writable) ExposedDropdownMenuAnchorType.PrimaryEditable
                        else ExposedDropdownMenuAnchorType.PrimaryNotEditable
                    )
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { showOptions = false },
                    modifier = Modifier.heightIn(max = 200.dp),
                    containerColor = Palette.white,
                    shape = AppShapes.b5,
                    border = BorderStroke(AppDimensions.primaryBorderWidth, Palette.primary)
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
                                    modifier = Modifier.size(20.dp),
                                    color = Palette.primary,
                                    strokeWidth = AppDimensions.primaryBorderWidth
                                )
                                Text(
                                    text = stringResource(R.string.list_loading, "aeropuertos"),
                                    color = Palette.black,
                                    fontSize = AppTextSizes.t14
                                )
                            }
                        }

                        airports.isEmpty() -> {
                            Text(
                                text = stringResource(R.string.list_empty, "aeropuertos"),
                                color = Palette.black,
                                fontSize = AppTextSizes.t14,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(AppSpacing.p12)
                            )
                        }

                        else -> {
                            airports.forEachIndexed { index, airport ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(AppShapes.b5)
                                        .padding(horizontal = AppSpacing.p8)
                                        .clickable {
                                            if (onAirportSelected != null) onAirportSelected(airport)
                                            else onValueChange(airport.iataCode)
                                            showOptions = false
                                        }
                                ) {
                                    Text(
                                        text = airport.airportInformation,
                                        color = Palette.black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = airport.locationInformation,
                                        color = Palette.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = AppTextSizes.t14
                                    )
                                }

                                if (index != airports.lastIndex) {
                                    Separator()
                                }
                            }
                        }
                    }
                }
            }
        } else {
            fieldContent(Modifier)
        }
        if (errorMsg.isNotBlank()) {
            Text(
                text = errorMsg,
                color = Palette.error,
                modifier = Modifier.padding(top = AppSpacing.p4)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TextFieldPreview() {
    IlicitanAirlinesTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p20),
            modifier = Modifier.padding(AppSpacing.p16)
        ) {
            TextField(
                title = "Origen",
                value = "",
                onValueChange = {},
                placeholder = "Ej: MAD",
                icon = R.drawable.ic_flight_takeoff
            )

            TextField(
                title = "Origen",
                value = "HND",
                onValueChange = {},
                placeholder = "Ej: MAD",
                icon = R.drawable.ic_flight_takeoff
            )

            TextField(
                title = "Origen",
                value = "HND",
                onValueChange = {},
                placeholder = "Ej: MAD",
                errorMsg = "Indica un origen válido",
                icon = R.drawable.ic_flight_takeoff
            )
        }
    }
}
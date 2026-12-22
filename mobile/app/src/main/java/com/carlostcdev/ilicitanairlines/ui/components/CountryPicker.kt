package com.carlostcdev.ilicitanairlines.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.enums.TextFieldIconPosition
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import java.text.Collator
import java.util.Locale

@Composable
fun CountryPicker(
    countryCode: String?,
    onCountrySelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.nationality)
) {
    var expanded by remember { mutableStateOf(false) }
    val locale = LocalConfiguration.current.locales[0]

    val countries = remember(locale) {
        val collator = Collator.getInstance(locale)
        Locale.getISOCountries().map { code ->
            code to Locale.Builder()
                .setRegion(code)
                .build()
                .getDisplayCountry(locale)
        }.sortedWith { first, second ->
            collator.compare(first.second, second.second)
        }
    }

    val selectedCountry = countries.firstOrNull { it.first == countryCode }?.second
    val isActive = expanded || selectedCountry != null

    Surface(
        modifier = modifier.fillMaxWidth(),
        onClick = { expanded = true },
        shape = AppShapes.b5,
        color = if (isActive) Palette.white else Palette.lightGray,
        border = if (isActive) BorderStroke(
            if (expanded) AppDimensions.bw2 else AppDimensions.bw1,
            Palette.primary
        ) else null
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = AppDimensions.s56)
                .padding(horizontal = AppSpacing.p16, vertical = AppSpacing.p8),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = if (isActive) Palette.primary else Palette.darkGray,
                    fontSize = if (selectedCountry != null) AppTextSizes.t14 else AppTextSizes.t16
                )
                selectedCountry?.let {
                    Text(
                        text = it,
                        color = Palette.black,
                        fontSize = AppTextSizes.t16
                    )
                }
            }
            Icon(
                painter = painterResource(R.drawable.ic_drop_down),
                contentDescription = null,
                tint = if (isActive) Palette.primary else Palette.darkGray,
                modifier = Modifier.size(AppDimensions.ic24)
            )
        }
    }

    if (expanded) {
        val searchState = rememberTextFieldState()
        val query = searchState.text.toString().trim()

        val filteredCountries = remember(countries, query) {
            countries.filter { [code, name] ->
                name.contains(query, ignoreCase = true) ||
                        code.equals(query, ignoreCase = true)
            }
        }

        Dialog(
            onDismissRequest = { expanded = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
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
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .clip(RoundedCornerShape(topStart = AppSpacing.p24, topEnd = AppSpacing.p24))
                        .background(Palette.white)
                        .padding(horizontal = AppSpacing.p12)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p10),
                        modifier = Modifier.padding(vertical = AppSpacing.p8)
                    ) {
                        IconButton(onClick = { expanded = false }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = stringResource(R.string.close),
                                tint = Palette.dark,
                                modifier = Modifier.size(AppDimensions.ic24)
                            )
                        }
                        Text(
                            text = title,
                            fontSize = AppTextSizes.t20,
                            fontWeight = FontWeight.Medium,
                            color = Palette.secondaryBlack
                        )
                    }

                    TextField(
                        state = searchState,
                        title = stringResource(R.string.search_country),
                        placeholder = stringResource(R.string.search_country_placeholder),
                        icon = R.drawable.ic_search,
                        iconPosition = TextFieldIconPosition.LEFT,
                        action = KeyboardOptions(imeAction = ImeAction.Search)
                    )

                    if (filteredCountries.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.list_empty,
                                    stringResource(R.string.countries)
                                ),
                                color = Palette.darkGray
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f)
                        ) {
                            itemsIndexed(
                                items = filteredCountries,
                                key = { _, country -> country.first }
                            ) { index, country ->
                                val [code, name] = country
                                val selected = code == countryCode

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = AppDimensions.s56)
                                        .clip(AppShapes.b5)
                                        .background(if (selected) Palette.lightGray else Palette.white)
                                        .selectable(
                                            selected = selected,
                                            onClick = {
                                                onCountrySelected(code)
                                                expanded = false
                                            }
                                        )
                                        .padding(AppSpacing.p12),
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = name,
                                        color = Palette.black,
                                        fontSize = AppTextSizes.t16,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = code,
                                        color = Palette.primary,
                                        fontSize = AppTextSizes.t16,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                if (index != filteredCountries.lastIndex) {
                                    HorizontalDivider(
                                        color = Palette.silverGray,
                                        thickness = AppDimensions.bw1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
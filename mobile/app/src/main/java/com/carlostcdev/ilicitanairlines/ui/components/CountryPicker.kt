package com.carlostcdev.ilicitanairlines.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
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

    Surface(
        modifier = modifier.fillMaxWidth(),
        onClick = { expanded = true },
        shape = AppShapes.b5,
        color = if (selectedCountry != null) Palette.white else Palette.lightGray,
        border = if (selectedCountry != null) BorderStroke(AppDimensions.bw1, Palette.primary) else null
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
                    color = if (selectedCountry != null) Palette.primary else Palette.darkGray,
                    fontSize = if (selectedCountry != null) AppTextSizes.t14 else AppTextSizes.t16
                )
                selectedCountry?.let {
                    Text(text = it, color = Palette.black)
                }
            }
            Icon(
                painter = painterResource(R.drawable.ic_drop_down),
                contentDescription = null,
                tint = Palette.primary
            )
        }
    }

    if (expanded) {
        val query = remember { TextFieldState() }
        val filteredCountries = countries.filter { [code, name] ->
            name.contains(query.text.toString().trim(), ignoreCase = true) ||
                    code.equals(query.text.toString().trim(), ignoreCase = true)
        }

        Dialog(onDismissRequest = { expanded = false }) {
            Surface(
                shape = AppShapes.b10,
                color = Palette.white
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.75f)
                        .padding(AppSpacing.p16),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                ) {
                    TextField(
                        state = query,
                        placeholder = stringResource(R.string.search_country),
                        icon = R.drawable.ic_search,
                        iconPosition = TextFieldIconPosition.LEFT
                    )

                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(filteredCountries) { [code, name] ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onCountrySelected(code)
                                        expanded = false
                                    }
                                    .padding(AppSpacing.p12),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = name,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = code,
                                    color = Palette.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
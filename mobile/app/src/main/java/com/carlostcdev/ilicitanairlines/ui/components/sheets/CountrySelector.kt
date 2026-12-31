package com.carlostcdev.ilicitanairlines.ui.components.sheets

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.fields.AppTextField
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.extensions.normalizeSearch
import java.text.Collator
import java.util.Locale

@Composable
fun CountrySelector(
    selectedCountry: String?,
    onCountrySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = LocalConfiguration.current.locales[0]
    val searchState = rememberTextFieldState()
    val query = searchState.text.toString().normalizeSearch()

    val countries = remember(locale) {
        val collator = Collator.getInstance(locale)
        Locale.getISOCountries().map { code ->
            val name = Locale.Builder().setRegion(code).build().getDisplayCountry(locale)
            Triple(code, name, name.normalizeSearch())
        }.sortedWith { first, second ->
            collator.compare(first.second, second.second)
        }
    }

    val filteredCountries = remember(countries, query) {
        if (query.isBlank()) countries
        else countries.filter {
            it.third.contains(query) || it.first.equals(query, ignoreCase = true)
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        AppTextField(
            state = searchState,
            title = stringResource(R.string.search_country),
            placeholder = stringResource(R.string.search_country_placeholder),
            leftIcon = R.drawable.ic_search,
            modifier = Modifier.padding(AppSpacing.p12),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
        )

        if (filteredCountries.isEmpty()) {
            Text(
                text = stringResource(R.string.list_empty, stringResource(R.string.countries)),
                color = Palette.darkGray,
                modifier = Modifier.padding(AppSpacing.p12)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp)
            ) {
                items(filteredCountries, key = { it.first }) { country ->
                    val selected = country.first == selectedCountry

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = country.second,
                                fontSize = AppTextSizes.t16,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) Palette.primary else Palette.black
                            )
                        },
                        trailingIcon = {
                            Text(
                                text = country.first,
                                fontSize = AppTextSizes.t14,
                                fontWeight = FontWeight.SemiBold,
                                color = Palette.primary
                            )
                        },
                        onClick = { onCountrySelected(country.first) }
                    )
                }
            }
        }
    }
}

@Composable
fun countryName(code: String?): String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(code, locale) {
        code?.let { Locale.Builder().setRegion(it).build().getDisplayCountry(locale) }.orEmpty()
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun CountrySelectorPreview() {
    IlicitanAirlinesTheme {
        CountrySelector(
            selectedCountry = "ES",
            onCountrySelected = {}
        )
    }
}
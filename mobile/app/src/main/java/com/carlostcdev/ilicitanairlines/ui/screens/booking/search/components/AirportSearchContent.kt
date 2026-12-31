package com.carlostcdev.ilicitanairlines.ui.screens.booking.search.components

import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.ui.components.others.Separator
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.components.fields.AppTextField
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

private val AirportRowShape = RoundedCornerShape(12.dp)

@Composable
fun AirportSearchContent(
    placeholder: String,
    airports: List<AirportResponse>,
    isLoading: Boolean,
    onAirportSelected: (AirportResponse) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    val animationsEnabled = remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) > 0f
    }
    val bannerTextShadow = remember(density) {
        with(density) {
            Shadow(
                color = Palette.transparentSecondary,
                offset = Offset(0f, 1.dp.toPx()),
                blurRadius = 6.dp.toPx()
            )
        }
    }
    val searchState = rememberTextFieldState()
    var tempSelectedAirport by remember { mutableStateOf<AirportResponse?>(null) }
    var displayedAirport by remember { mutableStateOf<AirportResponse?>(null) }
    var displayedBannerUrl by remember { mutableStateOf<String?>(null) }
    var fadingOutBannerUrl by remember { mutableStateOf<String?>(null) }
    val targetAirport = tempSelectedAirport?.takeIf { it.cityBannerUrl.isNotBlank() }
    val targetBannerUrl = targetAirport?.cityBannerUrl
    val collapsedBannerHeight = AppDimensions.s56 + AppSpacing.p20
    val expandedBannerHeight = 188.dp
    val bannerHeight by animateDpAsState(
        targetValue = if (displayedBannerUrl != null) expandedBannerHeight else collapsedBannerHeight,
        animationSpec = if (animationsEnabled) tween(300) else snap()
    )
    val scrimAlpha by animateFloatAsState(
        targetValue = if (displayedBannerUrl != null) 1f else 0f,
        animationSpec = if (animationsEnabled) tween(240) else snap()
    )
    val query = searchState.text.toString().trim()
    val filteredAirports = remember(airports, query) {
        if (query.isEmpty()) {
            airports
        } else {
            airports
                .filter {
                    it.iataCode.contains(query, ignoreCase = true) ||
                            it.cityName.contains(query, ignoreCase = true) ||
                            it.airportName.contains(query, ignoreCase = true) ||
                            it.countryName.contains(query, ignoreCase = true)
                }
                .sortedBy { airport ->
                    when {
                        airport.iataCode.equals(query, ignoreCase = true) -> 0
                        airport.iataCode.startsWith(query, ignoreCase = true) -> 1
                        airport.cityName.startsWith(query, ignoreCase = true) -> 2
                        else -> 3
                    }
                }
        }
    }
    val bannerLayers = remember(fadingOutBannerUrl, displayedBannerUrl, targetBannerUrl) {
        buildList {
            fadingOutBannerUrl?.let(::add)
            displayedBannerUrl?.let(::add)
            targetBannerUrl?.takeIf { it != displayedBannerUrl && it != fadingOutBannerUrl }?.let(::add)
        }
    }

    LaunchedEffect(targetBannerUrl, tempSelectedAirport) {
        when {
            tempSelectedAirport != null && targetBannerUrl == null -> {
                displayedBannerUrl = null
                fadingOutBannerUrl = null
                displayedAirport = null
            }
            targetBannerUrl != null && targetBannerUrl == fadingOutBannerUrl -> {
                displayedBannerUrl = targetBannerUrl
                displayedAirport = targetAirport
                fadingOutBannerUrl = null
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(bannerHeight)
                .clipToBounds()
                .background(Palette.primary)
        ) {
            bannerLayers.forEach { url ->
                key(url) {
                    val isVisible = url == displayedBannerUrl || url == fadingOutBannerUrl
                    val alpha by animateFloatAsState(
                        targetValue = if (isVisible) 1f else 0f,
                        animationSpec = if (animationsEnabled) tween(240) else snap(),
                        finishedListener = {
                            if (url == displayedBannerUrl && it == 1f) fadingOutBannerUrl = null
                        }
                    )
                    val description = remember(airports, url) {
                        airports.firstOrNull { it.cityBannerUrl == url }?.locationInformation
                    }
                    val imageRequest = remember(context, url) {
                        ImageRequest.Builder(context)
                            .data(url)
                            .build()
                    }
                    AsyncImage(
                        model = imageRequest,
                        contentDescription = description,
                        contentScale = ContentScale.Crop,
                        onSuccess = {
                            if (targetBannerUrl == url && displayedBannerUrl != url) {
                                fadingOutBannerUrl = if (animationsEnabled) displayedBannerUrl else null
                                displayedBannerUrl = url
                                displayedAirport = targetAirport
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.Top, unbounded = true)
                            .height(expandedBannerHeight)
                            .graphicsLayer { this.alpha = alpha }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = scrimAlpha }
                    .background(
                        Brush.verticalGradient(
                            0f to Palette.transparent,
                            0.8f to Palette.transparentDark,
                            1f to Palette.dark
                        )
                    )
            )

            displayedAirport?.let { airport ->
                val bannerTextStyle = LocalTextStyle.current.copy(shadow = bannerTextShadow)

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(
                            start = AppSpacing.p16,
                            end = AppSpacing.p16,
                            bottom = AppSpacing.p20 + AppSpacing.p12
                        )
                        .graphicsLayer { alpha = scrimAlpha },
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                ) {
                    Text(
                        text = airport.iataCode,
                        color = Palette.white,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-1).sp,
                        style = bannerTextStyle
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = airport.locationInformation,
                            color = Palette.white,
                            fontSize = AppTextSizes.t14,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = bannerTextStyle
                        )
                        Text(
                            text = airport.airportName,
                            color = Palette.white,
                            fontSize = AppTextSizes.t12,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = bannerTextStyle
                        )
                    }
                }
            }
        }

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(top = bannerHeight - AppSpacing.p20)
                .clip(RoundedCornerShape(topStart = AppSpacing.p20, topEnd = AppSpacing.p20))
                .background(Palette.white)
                .imePadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = AppSpacing.p16,
                        end = AppSpacing.p16,
                        top = AppSpacing.p16
                    )
            ) {
                AppTextField(
                    state = searchState,
                    title = stringResource(R.string.search_airport),
                    placeholder = placeholder,
                    leftIcon = R.drawable.ic_search,
                    autoFocus = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Search,
                        autoCorrectEnabled = false
                    )
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    isLoading -> AirportListLoadingState()

                    filteredAirports.isEmpty() -> AirportListEmptyState(query = query)

                    else -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = AppSpacing.p16,
                                    end = AppSpacing.p16,
                                    top = AppSpacing.p12,
                                    bottom = AppSpacing.p8
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
                        ) {
                            Text(
                                text = "${filteredAirports.size} ${stringResource(R.string.airports)}",
                                color = Palette.dark,
                                fontSize = AppTextSizes.t12,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                            )

                            Box(modifier = Modifier.weight(1f)) {
                                Separator()
                            }
                        }

                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .selectableGroup(),
                            contentPadding = PaddingValues(
                                start = AppSpacing.p16,
                                end = AppSpacing.p16,
                                top = AppSpacing.p4,
                                bottom = AppSpacing.p12
                            )
                        ) {
                            itemsIndexed(
                                items = filteredAirports,
                                key = { _, airport -> airport.id }
                            ) { index, airport ->
                                val isSelected = tempSelectedAirport?.id == airport.id

                                AirportEditorialRow(
                                    airport = airport,
                                    query = query,
                                    isSelected = isSelected,
                                    animationsEnabled = animationsEnabled,
                                    onClick = { tempSelectedAirport = airport },
                                    modifier = if (animationsEnabled) Modifier.animateItem() else Modifier
                                )

                                if (index != filteredAirports.lastIndex) {
                                    Box(modifier = Modifier.padding(horizontal = AppSpacing.p12)) {
                                        Separator()
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Palette.white)
                    .padding(
                        horizontal = AppSpacing.p16,
                        vertical = AppSpacing.p12
                    )
            ) {
                AppButton(
                    label = stringResource(R.string.confirm),
                    onClick = {
                        tempSelectedAirport?.let {
                            focusManager.clearFocus()
                            onAirportSelected(it)
                        }
                    },
                    enabled = tempSelectedAirport != null && !isLoading,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun AirportEditorialRow(
    airport: AirportResponse,
    query: String,
    isSelected: Boolean,
    animationsEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) Palette.transparentSecondary else Palette.white,
        animationSpec = if (animationsEnabled) tween(180) else snap()
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) Palette.primary else Palette.primary.copy(alpha = 0f),
        animationSpec = if (animationsEnabled) tween(180) else snap()
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(AirportRowShape)
            .background(containerColor)
            .border(
                width = 2.dp,
                color = borderColor,
                shape = AirportRowShape
            )
            .selectable(
                selected = isSelected,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.RadioButton,
                onClick = onClick
            )
            .heightIn(min = 76.dp)
            .padding(horizontal = AppSpacing.p12, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = highlightText(
                    text = airport.cityName,
                    query = query,
                    highlightColor = Palette.primary,
                    underline = isSelected
                ),
                color = Palette.black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp
            )

            Text(
                text = highlightText(
                    text = airport.airportName,
                    query = query,
                    highlightColor = Palette.primary,
                    underline = isSelected
                ),
                color = Palette.dark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = AppTextSizes.t12
            )

            Text(
                text = highlightText(
                    text = airport.countryName,
                    query = query,
                    highlightColor = Palette.primary,
                    underline = isSelected
                ),
                color = Palette.dark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = AppTextSizes.t12,
                fontWeight = FontWeight.Medium
            )
        }

        Text(
            text = highlightText(
                text = airport.iataCode,
                query = query,
                highlightColor = Palette.primary,
                minLength = 1,
                underline = true
            ),
            color = Palette.primary,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.End,
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-0.8).sp,
            modifier = Modifier.widthIn(min = 58.dp)
        )
    }
}

@Composable
private fun AirportListLoadingState() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.p16, vertical = AppSpacing.p24)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12)
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(AppDimensions.s20),
            color = Palette.primary,
            strokeWidth = AppDimensions.bw2
        )
        Text(
            text = stringResource(R.string.list_loading, stringResource(R.string.airports)),
            color = Palette.black,
            fontSize = AppTextSizes.t14,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun AirportListEmptyState(query: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.p16, vertical = AppSpacing.p24)
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_search),
            contentDescription = null,
            tint = Palette.primary,
            modifier = Modifier.size(AppDimensions.ic30)
        )
        Text(
            text = stringResource(R.string.list_empty, stringResource(R.string.airports)),
            color = Palette.black,
            fontSize = AppTextSizes.t16,
            fontWeight = FontWeight.SemiBold
        )
        if (query.isNotEmpty()) {
            Text(
                text = query,
                color = Palette.dark,
                fontSize = AppTextSizes.t14,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun highlightText(
    text: String,
    query: String,
    highlightColor: Color = Palette.primary,
    minLength: Int = 2,
    underline: Boolean = false
): AnnotatedString = buildAnnotatedString {
    append(text)
    if (query.length >= minLength) {
        var index = text.indexOf(query, ignoreCase = true)
        while (index >= 0) {
            val end = (index + query.length).coerceAtMost(text.length)
            addStyle(
                style = SpanStyle(
                    color = highlightColor,
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (underline) TextDecoration.Underline else TextDecoration.None
                ),
                start = index,
                end = end
            )
            index = text.indexOf(query, startIndex = end, ignoreCase = true)
        }
    }
}
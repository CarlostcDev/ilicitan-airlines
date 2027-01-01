package com.carlostcdev.ilicitanairlines.ui.components.layouts

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.graphicsLayer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.navigation.Baggages
import com.carlostcdev.ilicitanairlines.ui.navigation.Flights
import com.carlostcdev.ilicitanairlines.ui.navigation.HeaderItems
import com.carlostcdev.ilicitanairlines.ui.navigation.Passengers
import com.carlostcdev.ilicitanairlines.ui.navigation.Payment
import com.carlostcdev.ilicitanairlines.ui.navigation.Seats
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

private const val BOOKING_STEPS = 5

@Composable
fun BookingHeaderBar(
    onBack: () -> Unit,
    headerItem: HeaderItems.HeaderItem,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val step = when (headerItem.key) {
        is Flights -> 1
        is Baggages -> 2
        is Seats -> 3
        is Passengers -> 4
        is Payment -> 5
        else -> null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(AppDimensions.shadow)
            .background(Palette.white)
            .statusBarsPadding()
            .padding(top = AppSpacing.p8)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = AppSpacing.p12, end = AppSpacing.p16),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
        ) {
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()

            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.back),
                tint = Palette.black,
                modifier = Modifier
                    .size(AppDimensions.ic40)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = onBack
                    )
                    .background(if (isPressed) Palette.transparentSecondary else Palette.lightGray)
                    .padding(AppSpacing.p8)
            )
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                content()
            }
            if (headerItem.icon != null) {
                Icon(
                    painter = painterResource(headerItem.icon),
                    contentDescription = null,
                    tint = Palette.dark,
                    modifier = Modifier.size(AppDimensions.ic30)
                )
            }
        }
        BookingRouteStepper(step)
    }
}

@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
private fun BookingRouteStepper(step: Int?) {
    val initialStep = if (LocalInspectionMode.current) step else step?.minus(1)
    val position = remember { Animatable(initialStep?.toFloat() ?: 0f) }
    val rotation = remember { Animatable(90f) }
    var previousStep by remember { mutableIntStateOf(step ?: 0) }
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    if (step == null) {
        Spacer(Modifier.height(AppSpacing.p8))
        return
    }

    LaunchedEffect(step) {
        val targetRotation = when {
            step < previousStep -> -90f
            step > previousStep -> 90f
            else -> rotation.targetValue
        }

        previousStep = step

        if (rotation.value != targetRotation) {
            rotation.animateTo(targetRotation, tween(220))
        }

        position.animateTo(step.toFloat(), tween(450))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.p4),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.p12),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4)
        ) {
            repeat(BOOKING_STEPS) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(AppShapes.b5)
                        .background(Palette.silverGray)
                ) {
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth((position.value - index).coerceIn(0f, 1f))
                            .height(AppDimensions.s4)
                            .background(Palette.primary)
                    )
                }
            }
        }
        Icon(
            painter = painterResource(R.drawable.ic_aircraft),
            contentDescription = null,
            tint = Palette.primary,
            modifier = Modifier
                .align(BiasAlignment(2f * position.value / BOOKING_STEPS - 1f, 0f))
                .size(AppDimensions.ic24)
                .background(Palette.white)
                .padding(AppSpacing.p2)
                .graphicsLayer {
                    rotationZ = if (isRtl) -rotation.value else rotation.value
                }
        )
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun BookingHeaderBarPreview() {
    IlicitanAirlinesTheme {
        val headers = HeaderItems.getHeaderItems(isLogged = true, isReturn = true)

        Column(
            modifier = Modifier.background(Palette.lightGray),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p16)
        ) {
            BookingHeaderBar(
                onBack = {},
                headerItem = headers.first { it.key is Flights }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                ) {
                    Text("HKG", fontSize = AppTextSizes.t20, fontWeight = FontWeight.Bold, color = Palette.black)
                    Icon(
                        painter = painterResource(R.drawable.ic_aircraft),
                        contentDescription = null,
                        tint = Palette.primary,
                        modifier = Modifier.size(AppDimensions.ic24).rotate(90f)
                    )
                    Text("FUK", fontSize = AppTextSizes.t20, fontWeight = FontWeight.Bold, color = Palette.black)
                }
            }
            BookingHeaderBar(
                onBack = {},
                headerItem = headers.first { it.key == Payment }
            ) {
                Text(
                    text = stringResource(R.string.payment_title),
                    fontSize = AppTextSizes.t20,
                    fontWeight = FontWeight.Bold,
                    color = Palette.black
                )
            }
        }
    }
}
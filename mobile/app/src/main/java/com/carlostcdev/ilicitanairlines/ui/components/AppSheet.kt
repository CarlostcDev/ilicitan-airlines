package com.carlostcdev.ilicitanairlines.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import com.carlostcdev.ilicitanairlines.ui.enums.SheetType
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun BoxScope.AppSheet(
    modifier: Modifier = Modifier,
    position: SheetType = SheetType.TOP,
    peekHeight: Dp = AppSpacing.p26,
    initiallyExpanded: Boolean = false,
    content: @Composable ColumnScope.(onCollapse: () -> Unit) -> Unit
) {
    val scope = rememberCoroutineScope()
    val sheetState = remember(position) { AnchoredDraggableState(initialValue = initiallyExpanded) }
    val peekHeightPx = with(LocalDensity.current) { peekHeight.toPx() }
    val isTop = position == SheetType.TOP
    val shape = if (isTop) RoundedCornerShape(bottomStart = AppSpacing.p20, bottomEnd = AppSpacing.p20)
    else RoundedCornerShape(topStart = AppSpacing.p20, topEnd = AppSpacing.p20)

    val dragHandle: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(AppDimensions.s14)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    scope.launch { sheetState.animateTo(!sheetState.targetValue) }
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(width = AppDimensions.s48, height = AppDimensions.s4)
                    .background(Palette.lightGray, CircleShape)
            )
        }
    }

    Column(
        modifier = modifier
            .align(if (isTop) Alignment.TopCenter else Alignment.BottomCenter)
            .fillMaxWidth()
            .onSizeChanged { size ->
                val distance = (size.height - peekHeightPx).coerceAtLeast(0f)
                sheetState.updateAnchors(
                    DraggableAnchors {
                        true at 0f
                        false at if (isTop) -distance else distance
                    },
                    newTarget = sheetState.targetValue
                )
            }
            .offset { IntOffset(x = 0, y = if (sheetState.offset.isNaN()) 0 else sheetState.offset.roundToInt()) }
            .anchoredDraggable(state = sheetState, orientation = Orientation.Vertical)
    ) {
        if (!isTop) dragHandle()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Palette.white)
                .padding(AppSpacing.p12)
        ) {
            content {
                scope.launch { sheetState.animateTo(false) }
            }
        }
        if (isTop) dragHandle()
    }
}
package com.carlostcdev.ilicitanairlines.ui.components.others

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

@Composable
fun AnimatedWallpaper(
    wallpapers: List<String>,
    modifier: Modifier = Modifier,
    interval: Duration = 1.minutes,
    animationDuration: Int = 1000,
    gradient: Brush? = null,
    onLoadFinished: () -> Unit = {}
) {
    if (wallpapers.isEmpty()) return

    var wallpaperIndex by remember(wallpapers) {
        mutableIntStateOf(wallpapers.indices.random())
    }

    LaunchedEffect(wallpapers, interval) {
        if (wallpapers.size > 1) {
            while (true) {
                delay(interval)
                wallpaperIndex = (wallpaperIndex + 1) % wallpapers.size
            }
        }
    }

    Box(
        modifier = modifier.clipToBounds()
    ) {
        AnimatedContent(
            targetState = wallpaperIndex,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                slideInHorizontally(
                    animationSpec = tween(animationDuration),
                    initialOffsetX = { it }
                ) togetherWith slideOutHorizontally(
                    animationSpec = tween(animationDuration),
                    targetOffsetX = { -it }
                )
            },
            label = "WallpaperTransition"
        ) { index ->
            AsyncImage(
                model = wallpapers[index],
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                onSuccess = { onLoadFinished() },
                onError = { onLoadFinished() }
            )
        }

        gradient?.let {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(it)
            )
        }
    }
}
package com.carlostcdev.ilicitanairlines.ui.screens.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import com.carlostcdev.ilicitanairlines.ui.components.LoadingOverlay
import com.carlostcdev.ilicitanairlines.ui.components.Separator
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.minutes

@Composable
fun HomeScreen(
    user: UserAccountResponse?,
    isLogged: Boolean,
    onNavigateToRegister: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onProfile: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val wallpapers = stringArrayResource(R.array.home_wallpapers)
    var wallpaperIndex by remember { mutableIntStateOf(wallpapers.indices.random()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1.minutes)
            wallpaperIndex = (wallpaperIndex + 1) % wallpapers.size
        }
    }

    if (isLoading) {
        LoadingOverlay(
            message = stringResource(R.string.loading)
        )
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        AnimatedContent(
            targetState = wallpaperIndex,
            modifier = Modifier
                .matchParentSize()
                .clipToBounds(),
            transitionSpec = {
                slideInHorizontally(
                    animationSpec = tween(1000),
                    initialOffsetX = { it }
                ) togetherWith slideOutHorizontally(
                    animationSpec = tween(1000),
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
                onSuccess = { isLoading = false },
                onError = { isLoading = false }
            )
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to Palette.transparentGreen,
                        1f to Palette.darkBlack
                    )
                )
        )

        Row(
            modifier = Modifier
                .statusBarsPadding()
                .padding(AppSpacing.p20)
                .align(Alignment.TopEnd)
        ) {
            Box {
                Box(
                    modifier = Modifier
                        .size(AppDimensions.ic40)
                        .clip(CircleShape)
                        .border(AppDimensions.bw2, Palette.white, CircleShape)
                        .clickable {
                            if (isLogged) expanded = true
                            else onNavigateToLogin()
                        }
                ) {
                    AsyncImage(
                        model = stringResource(R.string.default_avatar_url),
                        contentDescription = stringResource(R.string.user_profile, user?.lastName.orEmpty(), user?.firstName.orEmpty()),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )

                    if (isLogged && !user?.profilePhotoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = user.profilePhotoUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    }
                }
                DropdownMenu(
                    expanded = expanded && isLogged,
                    onDismissRequest = { expanded = false },
                    containerColor = Palette.white,
                    shape = AppShapes.b5
                ) {
                    user?.let {
                        Column(
                            modifier = Modifier.padding(horizontal = AppSpacing.p8)
                        ) {
                            Text(
                                text = "${it.firstName} ${it.lastName}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = AppTextSizes.t16,
                                color = Palette.black
                            )
                            Text(
                                text = it.email,
                                fontSize = AppTextSizes.t12,
                                color = Palette.darkGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Separator()
                    }
                    DropdownMenuItem(
                        text = { Text("Mi perfil") },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_user),
                                contentDescription = null,
                                tint = Palette.primary,
                                modifier = Modifier.size(AppDimensions.ic24)
                            )
                        },
                        onClick = {
                            expanded = false
                            onProfile()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Mis reservas") },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_aircraft),
                                contentDescription = null,
                                tint = Palette.primary,
                                modifier = Modifier.size(AppDimensions.ic24)
                            )
                        },
                        onClick = {
                            expanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Configuración") },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_settings),
                                contentDescription = null,
                                tint = Palette.primary,
                                modifier = Modifier.size(AppDimensions.ic24)
                            )
                        },
                        onClick = {
                            expanded = false
                        }
                    )
                    Separator()
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Cerrar sesión",
                                color = Palette.error
                            )
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_logout),
                                contentDescription = null,
                                tint = Palette.error,
                                modifier = Modifier.size(AppDimensions.ic24)
                            )
                        },
                        onClick = {
                            expanded = false
                            onLogout()
                        },
                        modifier = Modifier.height(AppDimensions.s30)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeScreenPreview() {
    IlicitanAirlinesTheme {
        HomeScreen(
            user = null,
            isLogged = false,
            onNavigateToRegister = {},
            onNavigateToLogin = {},
            onProfile = {},
            onLogout = {}
        )
    }
}
package com.carlostcdev.ilicitanairlines.ui.screens.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel<SearchViewModel>()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val tabs: List<String> = stringArrayResource(R.array.search_tabs).toList()

    Column(modifier = modifier.fillMaxSize()) {
        PrimaryTabRow(
            selectedTabIndex = state.selectedTab,
            containerColor = Palette.white,
            contentColor = Palette.primary
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = state.selectedTab == index,
                    onClick = { viewModel.onChangeTab(index) },
                    text = { Text(title) },
                    selectedContentColor = Palette.primary,
                    unselectedContentColor = Palette.dark
                )
            }
        }

        when (state.selectedTab) {
            0 -> RoundTripContent()
            1 -> OneWayContent()
            2 -> GlobalViewContent()
        }
    }
}

@Composable
private fun RoundTripContent() {
    Text("Contenido de ida y vuelta")
}

@Composable
private fun OneWayContent() {
    Text("Contenido de solo ida")
}

@Composable
private fun GlobalViewContent() {
    Text("Contenido de vista global")
}
package com.selfguide.presentation.ui.points

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.selfguide.presentation.ads.AdmobBannerView
import com.selfguide.presentation.ads.AdmobNativeAdCard
import com.selfguide.presentation.strings.LocalStrings

@Composable
fun PointListScreen(
    viewModel: PointListViewModel,
    onOpenPoint: (String) -> Unit,
    modifier: Modifier = Modifier,
    showAds: Boolean = true,
    isUserAuthenticated: Boolean = false,
    userId: String? = null,
    accessToken: String? = null,
    suggestPlaceViewModelFactory: (() -> SuggestPlaceViewModel)? = null
) {
    val strings = LocalStrings.current
    var selectedTab by remember { mutableStateOf(0) }
    var showSuggestionSheet by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(strings.listTabName) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(strings.mapTabName) }
                )
            }

            when (selectedTab) {
                0 -> ListContent(viewModel = viewModel, onOpenPoint = onOpenPoint, showAds = showAds)
                1 -> MapContent(strings = strings)
            }
        }
    }

    if (showSuggestionSheet && suggestPlaceViewModelFactory != null) {
        // One ViewModel per opening, so the sheet always starts empty.
        val suggestPlaceViewModel = remember { suggestPlaceViewModelFactory() }
        DisposableEffect(suggestPlaceViewModel) {
            onDispose { suggestPlaceViewModel.clear() }
        }
        SuggestPlaceBottomSheet(
            viewModel = suggestPlaceViewModel,
            userId = userId,
            accessToken = accessToken,
            onDismiss = { showSuggestionSheet = false }
        )
    }
}

@Composable
private fun ListContent(viewModel: PointListViewModel, onOpenPoint: (String) -> Unit, showAds: Boolean) {
    val strings = LocalStrings.current
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            strings.listTitle,
            style = MaterialTheme.typography.headlineMedium
        )
        if (showAds) {
            Spacer(modifier = Modifier.height(8.dp))
            AdmobNativeAdCard(
                modifier = Modifier.fillMaxWidth(),
                adUnitId = "ca-app-pub-3940256099942544/2247696110"
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        when {
            uiState.isLoading -> CircularProgressIndicator()
            uiState.points.isEmpty() -> {
                Text(if (uiState.loadFailed) strings.pointsLoadFailed else strings.cityNoPoints)
                TextButton(onClick = { viewModel.onIntent(PointListIntent.Retry) }) {
                    Text(strings.tryAgain)
                }
            }
            else -> LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.points, key = { it.id }) { point ->
                    PointCard(point, onOpen = onOpenPoint)
                }
            }
        }
    }
}

@Composable
private fun MapContent(strings: com.selfguide.presentation.strings.SelfGuideStrings) {
    Box(modifier = Modifier.fillMaxSize()) {
        Text(
            strings.mapPlaceholder,
            modifier = Modifier.padding(16.dp)
        )
    }
}
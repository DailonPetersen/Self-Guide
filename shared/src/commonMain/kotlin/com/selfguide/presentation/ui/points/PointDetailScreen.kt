package com.selfguide.presentation.ui.points

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.selfguide.domain.model.TouristSpot
import com.selfguide.presentation.strings.LocalStrings

@Composable
fun PointDetailScreen(
    viewModel: PointDetailViewModel,
    onBack: () -> Unit,
    onConsumed: () -> Unit,
    onReportIssue: () -> Unit,
    audioPlayer: @Composable (TouristSpot) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val uiState by viewModel.uiState.collectAsState()
    val currentOnBack by rememberUpdatedState(onBack)
    val currentOnConsumed by rememberUpdatedState(onConsumed)
    val currentOnReportIssue by rememberUpdatedState(onReportIssue)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                PointDetailEffect.Consumed -> currentOnConsumed()
                PointDetailEffect.ReportIssue -> currentOnReportIssue()
                PointDetailEffect.Locked -> currentOnBack()
            }
        }
    }

    val point = uiState.point
    Column(modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        TextButton(onClick = onBack) {
            Text(strings.back)
        }

        when {
            uiState.isLoading -> CircularProgressIndicator()
            point == null -> Text(strings.pointNotFound)
            else -> PointDetails(point, uiState, viewModel::onIntent, audioPlayer)
        }
    }

    if (uiState.showReportSheet && point != null) {
        // One ViewModel per opening, so the sheet always starts empty.
        val reportViewModel = remember { ReportIssueViewModel() }
        DisposableEffect(reportViewModel) {
            onDispose { reportViewModel.clear() }
        }
        ReportIssueBottomSheet(
            viewModel = reportViewModel,
            pointId = point.id,
            onDismiss = { viewModel.onIntent(PointDetailIntent.DismissReport) },
            onSubmit = { _, _ -> viewModel.onIntent(PointDetailIntent.SubmitReport) }
        )
    }
}

@Composable
private fun PointDetails(
    point: TouristSpot,
    uiState: PointDetailUiState,
    onIntent: (PointDetailIntent) -> Unit,
    audioPlayer: @Composable (TouristSpot) -> Unit
) {
    val strings = LocalStrings.current

    Text(
        text = point.localizedTitle ?: point.name,
        style = MaterialTheme.typography.headlineMedium
    )
    point.primaryCategory?.let { Text(it, style = MaterialTheme.typography.titleSmall) }
    uiState.distanceMeters?.let {
        Text(
            text = "${strings.distanceLabel}: ${formatDistance(it, strings)}",
            style = MaterialTheme.typography.bodyMedium
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    audioPlayer(point)

    Spacer(modifier = Modifier.height(16.dp))

    Text(
        text = point.quickScript ?: point.fullScript ?: "",
        style = MaterialTheme.typography.bodyLarge
    )

    Spacer(modifier = Modifier.height(16.dp))

    point.openingHours?.let {
        Text("${strings.hoursLabel}: $it", style = MaterialTheme.typography.bodyMedium)
    }
    point.ticketCost?.let {
        Text("${strings.priceLabel}: $it", style = MaterialTheme.typography.bodyMedium)
    }

    Spacer(modifier = Modifier.height(24.dp))

    if (uiState.consumeFailed) {
        Text(strings.consumeFailed, color = MaterialTheme.colorScheme.error)
    }
    if (uiState.canConsume) {
        Button(onClick = { onIntent(PointDetailIntent.MarkConsumed) }, enabled = !uiState.isConsuming) {
            Text(strings.alreadyConsumedButton)
        }
    }

    TextButton(onClick = { onIntent(PointDetailIntent.OpenReport) }) {
        Text(strings.reportIncorrectData)
    }
}

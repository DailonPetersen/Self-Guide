package com.selfguide.presentation.ui.points

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.selfguide.domain.model.TouristSpot
import com.selfguide.domain.repository.GeofenceOrchestrator
import com.selfguide.presentation.strings.LocalStrings

@Composable
fun PointDetailScreen(
    viewModel: PointDetailViewModel,
    point: TouristSpot,
    geofenceOrchestrator: GeofenceOrchestrator,
    onMarkConsumed: () -> Unit,
    onReportIssue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val uiState by viewModel.uiState.collectAsState()
    val currentOnMarkConsumed by rememberUpdatedState(onMarkConsumed)
    val currentOnReportIssue by rememberUpdatedState(onReportIssue)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                PointDetailEffect.MarkConsumed -> currentOnMarkConsumed()
                PointDetailEffect.ReportIssue -> currentOnReportIssue()
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = point.localizedTitle ?: point.name,
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "${strings.distanceLabel}: ${point.distanceMeters}m",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = point.quickScript ?: point.fullScript ?: "",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "${strings.hoursLabel}: ${point.openingHours}",
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = "${strings.priceLabel}: ${point.ticketCost}",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = { viewModel.onIntent(PointDetailIntent.MarkConsumed) }) {
            Text(strings.alreadyConsumedButton)
        }

        TextButton(onClick = { viewModel.onIntent(PointDetailIntent.OpenReport) }) {
            Text(strings.reportIncorrectData)
        }
    }

    if (uiState.showReportSheet) {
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
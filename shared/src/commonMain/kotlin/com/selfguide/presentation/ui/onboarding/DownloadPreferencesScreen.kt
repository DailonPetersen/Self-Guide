package com.selfguide.presentation.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.DownloadMode
import com.selfguide.presentation.strings.LocalStrings

@Composable
fun DownloadPreferencesScreen(
    viewModel: DownloadPreferencesViewModel,
    onModeSelected: (DownloadMode, AudioVersion) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is DownloadPreferencesEffect.Confirmed -> onModeSelected(effect.mode, effect.version)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            strings.downloadPreferencesTitle,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            onClick = { viewModel.onIntent(DownloadPreferencesIntent.SelectMode(DownloadMode.ECONOMY)) },
            border = selectionBorder(uiState.selectedMode == DownloadMode.ECONOMY),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(strings.economyModeTitle, style = MaterialTheme.typography.titleMedium)
                Text(
                    strings.economyModeDesc,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            onClick = { viewModel.onIntent(DownloadPreferencesIntent.SelectMode(DownloadMode.OFFLINE)) },
            border = selectionBorder(uiState.selectedMode == DownloadMode.OFFLINE),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(strings.offlineModeTitle, style = MaterialTheme.typography.titleMedium)
                Text(
                    strings.offlineModeDesc,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            strings.audioVersionTitle,
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = uiState.selectedVersion == AudioVersion.FAST,
                onClick = { viewModel.onIntent(DownloadPreferencesIntent.SelectVersion(AudioVersion.FAST)) },
                label = { Text(strings.fastVersion) }
            )
            FilterChip(
                selected = uiState.selectedVersion == AudioVersion.FULL,
                onClick = { viewModel.onIntent(DownloadPreferencesIntent.SelectVersion(AudioVersion.FULL)) },
                label = { Text(strings.fullVersion) }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { viewModel.onIntent(DownloadPreferencesIntent.Confirm) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(strings.onboardingStartButton)
        }
    }
}

@Composable
private fun selectionBorder(selected: Boolean): BorderStroke? =
    if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null

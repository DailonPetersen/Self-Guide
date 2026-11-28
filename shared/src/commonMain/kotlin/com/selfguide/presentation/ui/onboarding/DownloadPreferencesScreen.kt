package com.selfguide.presentation.ui.onboarding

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.selfguide.audio.AudioVersion
import com.selfguide.audio.DownloadMode
import com.selfguide.presentation.strings.LocalStrings

@Composable
fun DownloadPreferencesScreen(
    onModeSelected: (DownloadMode, AudioVersion) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val selectedMode = remember { mutableStateOf(DownloadMode.ECONOMY) }
    val selectedVersion = remember { mutableStateOf(AudioVersion.FAST) }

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
            onClick = { selectedMode.value = DownloadMode.ECONOMY },
            enabled = selectedMode.value == DownloadMode.ECONOMY,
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
            onClick = { selectedMode.value = DownloadMode.OFFLINE },
            enabled = selectedMode.value == DownloadMode.OFFLINE,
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
                selected = selectedVersion.value == AudioVersion.FAST,
                onClick = { selectedVersion.value = AudioVersion.FAST },
                label = { Text(strings.fastVersion) }
            )
            FilterChip(
                selected = selectedVersion.value == AudioVersion.FULL,
                onClick = { selectedVersion.value = AudioVersion.FULL },
                label = { Text(strings.fullVersion) }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { onModeSelected(selectedMode.value, selectedVersion.value) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(strings.onboardingStartButton)
        }
    }
}
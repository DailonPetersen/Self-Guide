package com.selfguide.presentation.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.selfguide.domain.model.DownloadStatus
import com.selfguide.presentation.strings.LocalStrings

@Composable
fun SettingsCacheScreen(
    viewModel: SettingsCacheViewModel,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val uiState by viewModel.uiState.collectAsState()
    val progress = uiState.downloadProgress
    val cacheSizeMb = uiState.cacheSizeMb

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "${strings.guideData}: ${"%.2f".format(cacheSizeMb)} MB",
            style = MaterialTheme.typography.bodyLarge
        )

        if (progress.status == DownloadStatus.Downloading) {
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress.completed.toFloat() / progress.total.coerceAtLeast(1).toFloat() },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "${strings.downloadingAudio} ${progress.completed}/${progress.total}",
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (cacheSizeMb > 0) {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = { viewModel.onIntent(SettingsCacheIntent.ClearCache) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(strings.clearCache)
            }
        }
    }
}
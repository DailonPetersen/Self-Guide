package com.selfguide.presentation.ui.points

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.selfguide.domain.model.AudioDownloadError
import com.selfguide.domain.model.AudioState
import com.selfguide.domain.model.AudioVersion
import com.selfguide.presentation.strings.LocalStrings

/** Audio player of the point detail. Draws nothing when the point has no audio. */
@Composable
fun PointAudioPlayerSection(
    viewModel: PointAudioPlayerViewModel,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val uiState by viewModel.uiState.collectAsState()

    // Leaving the screen stops the audio.
    DisposableEffect(viewModel) {
        onDispose { viewModel.onIntent(PointAudioPlayerIntent.Release) }
    }

    val version = uiState.version ?: return
    val error = uiState.error ?: AudioDownloadError.FAILED.takeIf { uiState.audioState == AudioState.Error }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(strings.touristPointAudio, style = MaterialTheme.typography.titleMedium)
            Text(
                text = if (version == AudioVersion.FAST) strings.fastVersion else strings.fullVersion,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(12.dp))

            val toggle = { viewModel.onIntent(PointAudioPlayerIntent.TogglePlayback) }
            when {
                uiState.isDownloading -> {
                    CircularProgressIndicator(modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = uiState.downloadPercent
                            ?.let { "${strings.downloadingAudio} $it%" }
                            ?: strings.downloadingAudio,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                error != null -> {
                    Text(
                        text = when (error) {
                            AudioDownloadError.NOT_FOUND -> strings.audioNotAvailable
                            AudioDownloadError.NO_CONNECTION -> strings.audioNoConnection
                            AudioDownloadError.FAILED -> strings.audioLoadError
                        },
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = toggle, modifier = Modifier.fillMaxWidth()) {
                        Text(strings.tryAgain)
                    }
                }
                uiState.audioState == AudioState.Playing || uiState.audioState == AudioState.Paused -> {
                    LinearProgressIndicator(
                        progress = {
                            if (uiState.duration > 0) {
                                uiState.currentPosition.toFloat() / uiState.duration.toFloat()
                            } else {
                                0f
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    ) {
                        Text(formatTime(uiState.currentPosition), style = MaterialTheme.typography.bodySmall)
                        Text(formatTime(uiState.duration), style = MaterialTheme.typography.bodySmall)
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(onClick = toggle, modifier = Modifier.weight(1f)) {
                            Text(if (uiState.audioState == AudioState.Playing) strings.pause else strings.resume)
                        }
                        OutlinedButton(
                            onClick = { viewModel.onIntent(PointAudioPlayerIntent.Stop) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(strings.stop)
                        }
                    }
                }
                else -> {
                    Button(onClick = toggle, modifier = Modifier.fillMaxWidth()) {
                        Text(strings.play)
                    }
                }
            }

            uiState.alternativeVersion?.let { alternative ->
                TextButton(onClick = { viewModel.onIntent(PointAudioPlayerIntent.SwitchVersion) }) {
                    Text(
                        if (alternative == AudioVersion.FAST) strings.listenFastVersion
                        else strings.listenFullVersion
                    )
                }
            }
        }
    }
}

private fun formatTime(milliseconds: Long): String {
    val seconds = milliseconds / 1000
    return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
}

package com.selfguide.presentation.ui.points

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.selfguide.domain.model.AudioState
import com.selfguide.domain.model.TouristSpot
import com.selfguide.presentation.strings.LocalStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PointAudioPlayerScreen(
    point: TouristSpot,
    viewModel: PointAudioPlayerViewModel,
    preferFast: Boolean = true,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val uiState by viewModel.uiState.collectAsState()
    val audioUrl = if (preferFast) point.quickAudioUrl else point.fullAudioUrl

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = point.name,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        point.localizedTitle?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        point.quickScript?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        AudioPlayerSection(
            audioUrl = audioUrl,
            audioState = uiState.audioState,
            currentPosition = uiState.currentPosition,
            duration = uiState.duration,
            sliderPosition = uiState.sliderPosition,
            strings = strings,
            onDownloadClick = {
                audioUrl?.let { url ->
                    viewModel.onIntent(PointAudioPlayerIntent.Download(url, point.id))
                }
            },
            onPlayClick = {
                viewModel.onIntent(PointAudioPlayerIntent.TogglePlayback(point.id))
            },
            onPauseClick = {
                viewModel.onIntent(PointAudioPlayerIntent.Pause)
            },
            onStopClick = {
                viewModel.onIntent(PointAudioPlayerIntent.Stop)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AudioPlayerSection(
    audioUrl: String?,
    audioState: AudioState,
    currentPosition: Long,
    duration: Long,
    sliderPosition: Float,
    strings: com.selfguide.presentation.strings.SelfGuideStrings,
    onDownloadClick: () -> Unit,
    onPlayClick: () -> Unit,
    onPauseClick: () -> Unit,
    onStopClick: () -> Unit
) {
    if (audioUrl == null) return

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = strings.touristPointAudio,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            when (audioState) {
                AudioState.Idle -> {
                    Button(
                        onClick = onDownloadClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(strings.downloadAndPlayAudio)
                    }
                }
                AudioState.Downloading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = strings.downloadingAudio,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                AudioState.Ready -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = onPlayClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(strings.play)
                        }
                    }
                }
                AudioState.Playing -> {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Slider(
                            value = sliderPosition,
                            onValueChange = { },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            enabled = false
                        )

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Text(
                                text = formatTime(currentPosition),
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = formatTime(duration),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = onPauseClick,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(strings.pause)
                            }
                            OutlinedButton(
                                onClick = onStopClick,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(strings.stop)
                            }
                        }
                    }
                }
                AudioState.Paused -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = onPlayClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(strings.resume)
                        }
                        OutlinedButton(
                            onClick = onStopClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(strings.stop)
                        }
                    }
                }
                AudioState.Error -> {
                    Text(
                        text = strings.audioLoadError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Button(
                        onClick = onDownloadClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(strings.tryAgain)
                    }
                }
            }
        }
    }
}

private fun formatTime(milliseconds: Long): String {
    val seconds = (milliseconds / 1000).toInt()
    val minutes = seconds / 60
    val secs = seconds % 60
    return String.format("%d:%02d", minutes, secs)
}
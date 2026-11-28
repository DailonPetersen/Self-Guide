package com.selfguide.presentation.ui.points

import com.selfguide.domain.model.AudioState
import com.selfguide.domain.repository.AudioFileLocator
import com.selfguide.domain.repository.AudioPlayerService
import com.selfguide.presentation.mvi.MviViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PointAudioPlayerViewModel(
    private val audioPlayer: AudioPlayerService,
    private val audioFileLocator: AudioFileLocator
) : MviViewModel<PointAudioPlayerUiState, PointAudioPlayerIntent, Nothing>(PointAudioPlayerUiState()) {

    // Native players are driven from the main thread, so every player call stays on it.
    init {
        scope.launch(Dispatchers.Main) {
            audioPlayer.state.collect { audioState ->
                updateState { it.copy(audioState = audioState) }
                if (audioState == AudioState.Playing) {
                    val duration = audioPlayer.getDuration()
                    updateState { it.copy(duration = duration) }
                }
            }
        }
        scope.launch(Dispatchers.Main) {
            audioPlayer.progress.collect { progress ->
                updateState {
                    it.copy(
                        currentPosition = progress,
                        sliderPosition = if (it.duration > 0) {
                            progress.toFloat() / it.duration.toFloat()
                        } else {
                            it.sliderPosition
                        }
                    )
                }
            }
        }
    }

    override fun onIntent(intent: PointAudioPlayerIntent) {
        when (intent) {
            is PointAudioPlayerIntent.Download -> download(intent.url, intent.pointId)
            is PointAudioPlayerIntent.TogglePlayback -> togglePlayback(intent.pointId)
            PointAudioPlayerIntent.Pause -> audioPlayer.pause()
            PointAudioPlayerIntent.Stop -> audioPlayer.stop()
        }
    }

    private fun download(url: String, pointId: String) {
        scope.launch(Dispatchers.Main) { audioPlayer.downloadAudio(url, pointId) }
    }

    private fun togglePlayback(pointId: String) {
        scope.launch(Dispatchers.Main) {
            when (uiState.value.audioState) {
                AudioState.Idle, AudioState.Ready, AudioState.Paused ->
                    audioPlayer.play(audioFileLocator.getAudioFilePath(pointId))
                AudioState.Playing -> audioPlayer.pause()
                AudioState.Downloading, AudioState.Error -> Unit
            }
        }
    }
}

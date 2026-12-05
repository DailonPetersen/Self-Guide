package com.selfguide.presentation.ui.points

import com.selfguide.domain.model.AudioDownloadError
import com.selfguide.domain.model.AudioDownloadException
import com.selfguide.domain.model.AudioState
import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.TouristSpot
import com.selfguide.domain.model.audioUrl
import com.selfguide.domain.repository.AppSettingsStore
import com.selfguide.domain.repository.AudioPlayerService
import com.selfguide.domain.usecase.LoadPointAudioUseCase
import com.selfguide.presentation.mvi.MviViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Player of one point: downloads the default version when the screen opens and, with [autoPlay],
 * plays it as soon as it is available.
 */
class PointAudioPlayerViewModel(
    private val point: TouristSpot,
    autoPlay: Boolean,
    private val loadPointAudio: LoadPointAudioUseCase,
    private val settingsStore: AppSettingsStore,
    private val audioPlayer: AudioPlayerService
) : MviViewModel<PointAudioPlayerUiState, PointAudioPlayerIntent, Nothing>(PointAudioPlayerUiState()) {

    // The latest download and playback request; a new one replaces it.
    private var loadJob: Job? = null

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
                updateState { it.copy(currentPosition = progress) }
            }
        }
        loadJob = scope.launch(Dispatchers.Main) {
            val preferred = settingsStore.getAudioVersion()
            // A point with a single version plays that one.
            val version = listOf(preferred, preferred.other()).firstOrNull { point.audioUrl(it) != null }
                ?: return@launch
            show(version)
            load(version, play = autoPlay)
        }
    }

    override fun onIntent(intent: PointAudioPlayerIntent) {
        when (intent) {
            PointAudioPlayerIntent.TogglePlayback -> togglePlayback()
            PointAudioPlayerIntent.Stop -> audioPlayer.stop()
            PointAudioPlayerIntent.SwitchVersion -> switchVersion()
            PointAudioPlayerIntent.Release -> {
                loadJob?.cancel()
                audioPlayer.release()
            }
        }
    }

    private fun togglePlayback() {
        val state = uiState.value
        val version = state.version ?: return
        if (state.isDownloading) return
        when (state.audioState) {
            AudioState.Playing -> audioPlayer.pause()
            AudioState.Paused -> audioPlayer.resume()
            // The file failed while playing: it is downloaded again.
            AudioState.Error -> restart(version, discardFirst = true)
            AudioState.Idle, AudioState.Ready, AudioState.Downloading -> restart(version)
        }
    }

    private fun switchVersion() {
        val version = uiState.value.alternativeVersion ?: return
        show(version)
        restart(version)
    }

    private fun restart(version: AudioVersion, discardFirst: Boolean = false) {
        loadJob?.cancel()
        loadJob = scope.launch(Dispatchers.Main) {
            if (discardFirst) discard(version)
            load(version, play = true)
        }
    }

    private fun show(version: AudioVersion) {
        updateState {
            it.copy(
                version = version,
                alternativeVersion = version.other().takeIf { other -> point.audioUrl(other) != null }
            )
        }
    }

    private suspend fun load(version: AudioVersion, play: Boolean) {
        audioPlayer.stop()
        updateState { it.copy(isDownloading = true, downloadPercent = null, error = null, duration = 0L) }
        // A file already on the device comes back at once, without network.
        val result = withContext(Dispatchers.IO) {
            loadPointAudio(point, version) { percent ->
                updateState { it.copy(downloadPercent = percent) }
            }
        }
        val path = result.getOrElse { error ->
            val reason = (error as? AudioDownloadException)?.reason ?: AudioDownloadError.FAILED
            updateState { it.copy(isDownloading = false, error = reason) }
            return
        }
        updateState { it.copy(isDownloading = false) }
        if (play && audioPlayer.play(path).isFailure) {
            // A file that does not play must not stay as cached.
            discard(version)
            updateState { it.copy(error = AudioDownloadError.FAILED) }
        }
    }

    private suspend fun discard(version: AudioVersion) {
        withContext(Dispatchers.IO) { loadPointAudio.discard(point, version) }
    }

    private fun AudioVersion.other() = when (this) {
        AudioVersion.FAST -> AudioVersion.FULL
        AudioVersion.FULL -> AudioVersion.FAST
    }
}

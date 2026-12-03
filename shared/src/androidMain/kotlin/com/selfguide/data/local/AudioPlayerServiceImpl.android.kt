package com.selfguide.data.local

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.selfguide.domain.model.AudioState
import com.selfguide.domain.repository.AudioPlayerService
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine

actual class AudioPlayerServiceImpl actual constructor() : AudioPlayerService {
    private val _state = MutableStateFlow(AudioState.Idle)
    actual override val state: Flow<AudioState> = _state

    private val _progress = MutableStateFlow(0L)
    actual override val progress: Flow<Long> = _progress

    // The player is only touched on the main thread, progress updates included.
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    actual override suspend fun play(filePath: String): Result<Unit> {
        stop()
        val player = MediaPlayer()
        mediaPlayer = player
        return try {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            player.setDataSource(filePath)
            suspendCancellableCoroutine { continuation ->
                player.setOnPreparedListener { continuation.resume(Unit) }
                player.setOnErrorListener { _, what, extra ->
                    Log.w("Audio", "Player error $what/$extra")
                    if (continuation.isActive) {
                        continuation.resumeWithException(IOException("Audio cannot be played"))
                    } else {
                        stopProgressUpdates()
                        _state.value = AudioState.Error
                    }
                    true
                }
                player.prepareAsync()
            }
            player.setOnCompletionListener {
                stopProgressUpdates()
                _progress.value = 0L
                _state.value = AudioState.Idle
            }
            player.start()
            _state.value = AudioState.Playing
            startProgressUpdates()
            Result.success(Unit)
        } catch (e: CancellationException) {
            // A newer call may already own another player.
            if (mediaPlayer === player) stop()
            throw e
        } catch (e: Exception) {
            if (mediaPlayer === player) {
                stop()
                _state.value = AudioState.Error
            }
            Result.failure(e)
        }
    }

    actual override fun pause() {
        if (_state.value != AudioState.Playing) return
        mediaPlayer?.pause()
        stopProgressUpdates()
        _state.value = AudioState.Paused
    }

    actual override fun resume() {
        if (_state.value != AudioState.Paused) return
        mediaPlayer?.start()
        _state.value = AudioState.Playing
        startProgressUpdates()
    }

    actual override fun stop() {
        stopProgressUpdates()
        mediaPlayer?.release()
        mediaPlayer = null
        _progress.value = 0L
        _state.value = AudioState.Idle
    }

    // Nothing else is held; a later play creates a new player.
    actual override fun release() = stop()

    actual override suspend fun getCurrentPosition(): Long = mediaPlayer?.currentPosition?.toLong() ?: 0L

    actual override suspend fun getDuration(): Long = mediaPlayer?.duration?.toLong() ?: 0L

    private fun startProgressUpdates() {
        stopProgressUpdates()
        progressJob = scope.launch {
            while (true) {
                _progress.value = getCurrentPosition()
                delay(200)
            }
        }
    }

    private fun stopProgressUpdates() {
        progressJob?.cancel()
        progressJob = null
    }
}

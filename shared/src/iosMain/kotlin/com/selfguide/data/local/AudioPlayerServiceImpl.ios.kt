package com.selfguide.data.local

import com.selfguide.domain.model.AudioState
import com.selfguide.domain.repository.AudioPlayerService
import kotlin.coroutines.resume
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import platform.AVFAudio.AVAudioPlayer
import platform.Foundation.NSURL

actual class AudioPlayerServiceImpl actual constructor() : AudioPlayerService {
    private val _state = MutableStateFlow(AudioState.Idle)
    actual override val state: Flow<AudioState> = _state
    
    private val _progress = MutableStateFlow(0L)
    actual override val progress: Flow<Long> = _progress
    
    private var audioPlayer: AVAudioPlayer? = null
    
    actual override suspend fun play(filePath: String): Result<Unit> {
        return suspendCoroutine { continuation ->
            try {
                val fileURL = NSURL.fileURLWithPath(filePath)
                val player = AVAudioPlayer(contentsOfURL = fileURL, error = null)
                
                audioPlayer = player
                player.prepareToPlay()
                player.play()
                _state.update { AudioState.Playing }
                continuation.resume(Result.success(Unit))
            } catch (e: Exception) {
                _state.update { AudioState.Error }
                continuation.resume(Result.failure(e))
            }
        }
    }
    
    actual override fun pause() {
        audioPlayer?.takeIf { it.playing }?.let {
            it.pause()
            _state.update { AudioState.Paused }
        }
    }
    
    actual override fun resume() {
        audioPlayer?.takeIf { !it.playing }?.let {
            it.play()
            _state.update { AudioState.Playing }
        }
    }

    actual override fun stop() {
        audioPlayer?.takeIf { it.playing || it.currentTime > 0 }?.let {
            it.stop()
            it.setCurrentTime(0.0)
        }
        _state.update { AudioState.Idle }
    }
    
    actual override fun release() {
        audioPlayer?.stop()
        audioPlayer = null
        _state.update { AudioState.Idle }
    }
    
    actual override suspend fun getCurrentPosition(): Long {
        return (audioPlayer?.currentTime?.times(1000)?.toLong() ?: 0L)
    }
    
    actual override suspend fun getDuration(): Long {
        return (audioPlayer?.duration?.times(1000)?.toLong() ?: 0L)
    }
}

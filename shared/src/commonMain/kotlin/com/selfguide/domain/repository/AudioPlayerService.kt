package com.selfguide.domain.repository

import com.selfguide.domain.model.AudioState
import kotlinx.coroutines.flow.Flow

/** Plays local files only. Every call must be made on the main thread. */
interface AudioPlayerService {

    val state: Flow<AudioState>

    val progress: Flow<Long>

    /** Plays the file from the start. */
    suspend fun play(filePath: String): Result<Unit>

    fun pause()

    /** Continues a paused playback. */
    fun resume()

    fun stop()

    fun release()

    suspend fun getCurrentPosition(): Long

    suspend fun getDuration(): Long
}

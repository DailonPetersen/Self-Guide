package com.selfguide.domain.repository

import com.selfguide.domain.model.AudioState
import kotlinx.coroutines.flow.Flow

interface AudioPlayerService {

    val state: Flow<AudioState>

    val progress: Flow<Long>

    suspend fun downloadAudio(url: String, fileName: String): Result<Unit>

    suspend fun play(filePath: String): Result<Unit>

    fun pause()

    fun stop()

    fun release()

    suspend fun getCurrentPosition(): Long

    suspend fun getDuration(): Long
}

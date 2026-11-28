package com.selfguide.data.local

import com.selfguide.domain.model.AudioState
import com.selfguide.domain.repository.AudioPlayerService
import kotlin.native.concurrent.ThreadLocal
import kotlinx.coroutines.flow.Flow

@ThreadLocal
expect class AudioPlayerServiceImpl() : AudioPlayerService {
    override val state: Flow<AudioState>
    override val progress: Flow<Long>

    override suspend fun downloadAudio(url: String, fileName: String): Result<Unit>

    override suspend fun play(filePath: String): Result<Unit>

    override fun pause()

    override fun stop()

    override fun release()

    override suspend fun getCurrentPosition(): Long

    override suspend fun getDuration(): Long
}

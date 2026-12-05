package com.selfguide.data.local

import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.DownloadProgress
import com.selfguide.domain.model.TouristSpot
import com.selfguide.domain.repository.AudioCacheManager
import com.selfguide.domain.repository.AudioDownloader
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

expect class AudioDownloadManagerImpl() : AudioDownloader, AudioCacheManager {
    override val downloadProgress: StateFlow<DownloadProgress>
    override val cacheSizeMb: Flow<Double>

    override suspend fun download(
        pointId: String,
        version: AudioVersion,
        url: String,
        contentHash: String?,
        onProgress: (Int) -> Unit
    ): Result<String>

    override suspend fun startDownloadForPoints(
        points: List<TouristSpot>,
        offlineMode: Boolean,
        defaultVersion: AudioVersion
    ): List<String>

    override suspend fun clearCache()

    override suspend fun deleteAudio(pointId: String, version: AudioVersion, url: String, contentHash: String?)

    override suspend fun deleteAudiosExcept(pointIds: List<String>)
}

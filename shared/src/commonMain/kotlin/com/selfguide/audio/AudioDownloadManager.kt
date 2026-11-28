package com.selfguide.audio

import com.selfguide.domain.model.TouristSpot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

enum class DownloadStatus {
    Idle,
    Downloading,
    Completed,
    Error,
    Cleaning
}

enum class AudioVersion {
    FAST, FULL
}

data class DownloadProgress(
    val completed: Int,
    val total: Int,
    val status: DownloadStatus,
    val lastError: String? = null
)

expect class AudioDownloadManager {
    constructor()
    val downloadProgress: MutableStateFlow<DownloadProgress>
    val cacheSizeMb: Flow<Double>

    suspend fun startDownloadForPoints(
        points: List<TouristSpot>,
        offlineMode: Boolean,
        defaultVersion: AudioVersion
    )

    suspend fun clearCache()

    suspend fun deleteRemovedAudios(
        previousPoints: List<String>,
        newPoints: List<String>
    )
}
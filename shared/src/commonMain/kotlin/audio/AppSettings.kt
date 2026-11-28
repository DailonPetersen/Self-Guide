package com.selfguide.audio

import kotlinx.coroutines.flow.Flow

enum class DownloadMode {
    ECONOMY, OFFLINE
}

expect class AppSettings {
    suspend fun getDownloadMode(): DownloadMode
    suspend fun setDownloadMode(mode: DownloadMode)
    
    suspend fun getAudioVersion(): AudioVersion
    suspend fun setAudioVersion(version: AudioVersion)
}

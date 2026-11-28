package com.selfguide.domain.model

enum class AudioVersion {
    FAST, FULL
}

enum class DownloadMode {
    ECONOMY, OFFLINE
}

enum class DownloadStatus {
    Idle,
    Downloading,
    Completed,
    Error,
    Cleaning
}

data class DownloadProgress(
    val completed: Int,
    val total: Int,
    val status: DownloadStatus,
    val lastError: String? = null
)

enum class AudioState {
    Idle,
    Downloading,
    Ready,
    Playing,
    Paused,
    Error
}

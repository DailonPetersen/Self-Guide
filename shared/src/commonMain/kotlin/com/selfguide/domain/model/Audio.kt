package com.selfguide.domain.model

enum class AudioVersion {
    FAST, FULL
}

fun TouristSpot.audioUrl(version: AudioVersion): String? = when (version) {
    AudioVersion.FAST -> quickAudioUrl
    AudioVersion.FULL -> fullAudioUrl
}?.takeIf { it.isNotBlank() }

enum class AudioDownloadError {
    /** The server does not have the file. */
    NOT_FOUND,
    NO_CONNECTION,
    FAILED
}

class AudioDownloadException(val reason: AudioDownloadError) : Exception("Audio download failed: $reason")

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

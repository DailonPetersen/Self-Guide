package com.selfguide.presentation.ui.points

import com.selfguide.domain.model.AudioDownloadError
import com.selfguide.domain.model.AudioState
import com.selfguide.domain.model.AudioVersion

data class PointAudioPlayerUiState(
    /** `null` while the preference loads, or when the point has no audio. */
    val version: AudioVersion? = null,
    /** `null` when the point has no other version. */
    val alternativeVersion: AudioVersion? = null,
    val isDownloading: Boolean = false,
    /** `null` when the size of the download is unknown. */
    val downloadPercent: Int? = null,
    val error: AudioDownloadError? = null,
    /** State of the playback only. */
    val audioState: AudioState = AudioState.Idle,
    val currentPosition: Long = 0L,
    val duration: Long = 0L
)

package com.selfguide.presentation.ui.settings

import com.selfguide.domain.model.DownloadProgress
import com.selfguide.domain.model.DownloadStatus

data class SettingsCacheUiState(
    val cacheSizeMb: Double = 0.0,
    val downloadProgress: DownloadProgress = DownloadProgress(0, 0, DownloadStatus.Idle)
)

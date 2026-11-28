package com.selfguide.presentation.ui.onboarding

import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.DownloadMode

data class DownloadPreferencesUiState(
    val selectedMode: DownloadMode = DownloadMode.ECONOMY,
    val selectedVersion: AudioVersion = AudioVersion.FAST
)

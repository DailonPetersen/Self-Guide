package com.selfguide.presentation.ui.onboarding

import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.DownloadMode

sealed interface DownloadPreferencesIntent {
    data class SelectMode(val mode: DownloadMode) : DownloadPreferencesIntent
    data class SelectVersion(val version: AudioVersion) : DownloadPreferencesIntent
    data object Confirm : DownloadPreferencesIntent
}

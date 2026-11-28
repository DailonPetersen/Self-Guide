package com.selfguide.presentation.ui.onboarding

import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.DownloadMode

sealed interface DownloadPreferencesEffect {
    data class Confirmed(val mode: DownloadMode, val version: AudioVersion) : DownloadPreferencesEffect
}

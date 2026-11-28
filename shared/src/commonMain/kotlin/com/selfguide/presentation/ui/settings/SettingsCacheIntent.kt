package com.selfguide.presentation.ui.settings

sealed interface SettingsCacheIntent {
    data object ClearCache : SettingsCacheIntent
}

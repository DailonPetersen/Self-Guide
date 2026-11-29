package com.selfguide.data.local

import android.content.Context
import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.DownloadMode
import com.selfguide.domain.model.LocationMode
import com.selfguide.domain.repository.AppSettingsStore

actual class AppSettingsStoreImpl actual constructor() : AppSettingsStore {

    actual override suspend fun getDownloadMode(): DownloadMode {
        val prefs = AndroidPreferences.getPrefs()
        val value = prefs.getString("download_mode", DownloadMode.ECONOMY.name)
        return DownloadMode.valueOf(value ?: DownloadMode.ECONOMY.name)
    }

    actual override suspend fun setDownloadMode(mode: DownloadMode) {
        val prefs = AndroidPreferences.getPrefs()
        prefs.edit().putString("download_mode", mode.name).apply()
    }

    actual override suspend fun getAudioVersion(): AudioVersion {
        val prefs = AndroidPreferences.getPrefs()
        val value = prefs.getString("audio_version", AudioVersion.FAST.name)
        return AudioVersion.valueOf(value ?: AudioVersion.FAST.name)
    }

    actual override suspend fun setAudioVersion(version: AudioVersion) {
        val prefs = AndroidPreferences.getPrefs()
        prefs.edit().putString("audio_version", version.name).apply()
    }

    actual override suspend fun isOnboardingCompleted(): Boolean =
        AndroidPreferences.getPrefs().getBoolean("onboarding_concluido", false)

    actual override suspend fun setOnboardingCompleted() {
        AndroidPreferences.getPrefs().edit().putBoolean("onboarding_concluido", true).apply()
    }

    actual override suspend fun getLocationMode(): LocationMode {
        val value = AndroidPreferences.getPrefs().getString("location_mode", LocationMode.GPS.name)
        return LocationMode.valueOf(value ?: LocationMode.GPS.name)
    }

    actual override suspend fun setLocationMode(mode: LocationMode) {
        AndroidPreferences.getPrefs().edit().putString("location_mode", mode.name).apply()
    }
}

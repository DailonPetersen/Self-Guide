package com.selfguide.data.local

import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.DownloadMode
import com.selfguide.domain.model.LocationMode
import com.selfguide.domain.repository.AppSettingsStore
import platform.Foundation.NSUserDefaults

actual class AppSettingsStoreImpl actual constructor() : AppSettingsStore {

    private val defaults = NSUserDefaults.standardUserDefaults

    actual override suspend fun getDownloadMode(): DownloadMode {
        val value = defaults.stringForKey("download_mode") ?: DownloadMode.ECONOMY.name
        return DownloadMode.valueOf(value)
    }

    actual override suspend fun setDownloadMode(mode: DownloadMode) {
        defaults.setObject(mode.name, forKey = "download_mode")
    }

    actual override suspend fun getAudioVersion(): AudioVersion {
        val value = defaults.stringForKey("audio_version") ?: AudioVersion.FAST.name
        return AudioVersion.valueOf(value)
    }

    actual override suspend fun setAudioVersion(version: AudioVersion) {
        defaults.setObject(version.name, forKey = "audio_version")
    }

    actual override suspend fun isOnboardingCompleted(): Boolean =
        defaults.boolForKey("onboarding_concluido")

    actual override suspend fun setOnboardingCompleted() {
        defaults.setBool(true, forKey = "onboarding_concluido")
    }

    actual override suspend fun getLocationMode(): LocationMode {
        val value = defaults.stringForKey("location_mode") ?: LocationMode.GPS.name
        return LocationMode.valueOf(value)
    }

    actual override suspend fun setLocationMode(mode: LocationMode) {
        defaults.setObject(mode.name, forKey = "location_mode")
    }
}

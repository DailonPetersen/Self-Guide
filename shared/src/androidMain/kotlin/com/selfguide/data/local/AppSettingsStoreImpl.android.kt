package com.selfguide.data.local

import android.content.Context
import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.DownloadMode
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
}

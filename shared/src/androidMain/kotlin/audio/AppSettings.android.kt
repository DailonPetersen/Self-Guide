package com.selfguide.audio

import android.content.Context
import com.selfguide.data.local.AndroidPreferences

actual class AppSettings {

    actual suspend fun getDownloadMode(): DownloadMode {
        val prefs = AndroidPreferences.getPrefs()
        val value = prefs.getString("download_mode", DownloadMode.ECONOMY.name)
        return DownloadMode.valueOf(value ?: DownloadMode.ECONOMY.name)
    }

    actual suspend fun setDownloadMode(mode: DownloadMode) {
        val prefs = AndroidPreferences.getPrefs()
        prefs.edit().putString("download_mode", mode.name).apply()
    }

    actual suspend fun getAudioVersion(): AudioVersion {
        val prefs = AndroidPreferences.getPrefs()
        val value = prefs.getString("audio_version", AudioVersion.FAST.name)
        return AudioVersion.valueOf(value ?: AudioVersion.FAST.name)
    }

    actual suspend fun setAudioVersion(version: AudioVersion) {
        val prefs = AndroidPreferences.getPrefs()
        prefs.edit().putString("audio_version", version.name).apply()
    }
}

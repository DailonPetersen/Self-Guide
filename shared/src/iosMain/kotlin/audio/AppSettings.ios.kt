package com.selfguide.audio

import platform.Foundation.NSUserDefaults

actual class AppSettings {

    private val defaults = NSUserDefaults.standardUserDefaults

    actual suspend fun getDownloadMode(): DownloadMode {
        val value = defaults.stringForKey("download_mode") ?: DownloadMode.ECONOMY.name
        return DownloadMode.valueOf(value)
    }

    actual suspend fun setDownloadMode(mode: DownloadMode) {
        defaults.setObject(mode.name, forKey = "download_mode")
    }

    actual suspend fun getAudioVersion(): AudioVersion {
        val value = defaults.stringForKey("audio_version") ?: AudioVersion.FAST.name
        return AudioVersion.valueOf(value)
    }

    actual suspend fun setAudioVersion(version: AudioVersion) {
        defaults.setObject(version.name, forKey = "audio_version")
    }
}

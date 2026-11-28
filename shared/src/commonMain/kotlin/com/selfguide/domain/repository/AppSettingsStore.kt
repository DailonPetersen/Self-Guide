package com.selfguide.domain.repository

import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.DownloadMode

interface AppSettingsStore {

    suspend fun getDownloadMode(): DownloadMode

    suspend fun setDownloadMode(mode: DownloadMode)

    suspend fun getAudioVersion(): AudioVersion

    suspend fun setAudioVersion(version: AudioVersion)
}

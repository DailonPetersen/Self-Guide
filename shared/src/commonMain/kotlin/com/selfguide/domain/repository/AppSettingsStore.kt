package com.selfguide.domain.repository

import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.DownloadMode
import com.selfguide.domain.model.LocationMode

interface AppSettingsStore {

    suspend fun getDownloadMode(): DownloadMode

    suspend fun setDownloadMode(mode: DownloadMode)

    suspend fun getAudioVersion(): AudioVersion

    suspend fun setAudioVersion(version: AudioVersion)

    suspend fun isOnboardingCompleted(): Boolean

    suspend fun setOnboardingCompleted()

    suspend fun getLocationMode(): LocationMode

    suspend fun setLocationMode(mode: LocationMode)
}

package com.selfguide.data.local

import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.City
import com.selfguide.domain.model.DownloadMode
import com.selfguide.domain.model.LocationMode
import com.selfguide.domain.repository.AppSettingsStore

expect class AppSettingsStoreImpl() : AppSettingsStore {
    override suspend fun getDownloadMode(): DownloadMode
    override suspend fun setDownloadMode(mode: DownloadMode)

    override suspend fun getAudioVersion(): AudioVersion
    override suspend fun setAudioVersion(version: AudioVersion)

    override suspend fun isOnboardingCompleted(): Boolean
    override suspend fun setOnboardingCompleted()

    override suspend fun getLocationMode(): LocationMode
    override suspend fun setLocationMode(mode: LocationMode)

    override suspend fun getSelectedCity(): City?
    override suspend fun setSelectedCity(city: City)
    override suspend fun clearSelectedCity()
}

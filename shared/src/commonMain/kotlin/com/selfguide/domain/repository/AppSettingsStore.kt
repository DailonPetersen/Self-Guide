package com.selfguide.domain.repository

import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.City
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

    /** City whose points are in the local cache; `null` when the cache does not come from a city search. */
    suspend fun getSelectedCity(): City?

    suspend fun setSelectedCity(city: City)

    suspend fun clearSelectedCity()
}

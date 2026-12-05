package com.selfguide.domain.usecase

import com.selfguide.domain.model.City
import com.selfguide.domain.model.TouristSpot
import com.selfguide.domain.repository.AppSettingsStore
import com.selfguide.domain.repository.TouristSpotRepository

/** Loads the points of a city, without geofences, and remembers the city. */
class LoadCityPointsUseCase(
    private val repository: TouristSpotRepository,
    private val startGeofencing: StartGeofencingUseCase,
    private val settingsStore: AppSettingsStore,
    private val offlineAudios: OfflineAudiosUseCase
) {
    suspend operator fun invoke(userId: String, city: City, language: String = "pt-BR"): Result<List<TouristSpot>> {
        // The city points replace the cache the geofences were built from.
        startGeofencing.stop()
        // The cache only answers for the city that filled it.
        val cacheFromThisCity = settingsStore.getSelectedCity() == city
        return repository.findNearbyPoints(
            userId,
            city.latitude,
            city.longitude,
            language,
            useCacheOnFailure = cacheFromThisCity
        ).map { points ->
            settingsStore.setSelectedCity(city)
            offlineAudios.downloadActivePoints()
            // The inactive ones are the offline substitutes.
            points.filter { it.isActive }
        }
    }
}

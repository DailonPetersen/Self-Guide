package com.selfguide.domain.usecase

import com.selfguide.domain.model.TouristSpot
import com.selfguide.domain.repository.AppSettingsStore
import com.selfguide.domain.repository.TouristSpotRepository

/** Cached points of the GPS list, for when the geofences could not be started. */
class GetCachedPointsUseCase(
    private val repository: TouristSpotRepository,
    private val settingsStore: AppSettingsStore
) {
    // A cache filled by a city search does not answer for the current position.
    suspend operator fun invoke(): List<TouristSpot> =
        if (settingsStore.getSelectedCity() != null) emptyList()
        else repository.getCachedPoints().getOrElse { emptyList() }
}

package com.selfguide.domain.usecase

import com.selfguide.domain.model.TouristSpot
import com.selfguide.domain.repository.TouristSpotRepository

class FindNearbyPointsUseCase(
    private val repository: TouristSpotRepository
) {
    suspend operator fun invoke(
        userId: String,
        latitude: Double,
        longitude: Double,
        language: String = "pt-BR"
    ): Result<List<TouristSpot>> = repository.findNearbyPoints(userId, latitude, longitude, language)
}
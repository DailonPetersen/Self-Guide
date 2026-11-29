package com.selfguide.domain.usecase

import com.selfguide.domain.model.TouristSpot
import com.selfguide.domain.repository.TouristSpotRepository

class RecordConsumptionUseCase(
    private val repository: TouristSpotRepository
) {
    suspend operator fun invoke(userId: String, pointId: String): Result<TouristSpot?> =
        repository.markAsConsumed(userId, pointId)
}
package com.selfguide.domain.usecase

import com.selfguide.domain.repository.TouristSpotRepository

class RecordConsumptionUseCase(
    private val repository: TouristSpotRepository
) {
    suspend operator fun invoke(userId: String, pointId: String): Result<Unit> =
        repository.markAsConsumed(userId, pointId)
}
package com.selfguide.domain.usecase

import com.selfguide.domain.repository.TouristSpotRepository

class SyncConsumptionHistoryUseCase(
    private val repository: TouristSpotRepository
) {
    suspend operator fun invoke(userId: String): Result<Int> = repository.syncConsumptionHistory(userId)
}
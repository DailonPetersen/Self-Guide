package com.selfguide.domain.usecase

import com.selfguide.domain.repository.TouristSpotRepository

class VerifyContentHashUseCase(
    private val repository: TouristSpotRepository
) {
    suspend operator fun invoke(userId: String, points: List<Pair<String, String>>): Result<List<String>> =
        repository.verifyContentHash(userId, points)
}
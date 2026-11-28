package com.selfguide.domain.usecase

import com.selfguide.domain.model.TouristSpot
import com.selfguide.domain.repository.TouristSpotRepository

class GetPointByIdUseCase(
    private val repository: TouristSpotRepository
) {
    suspend operator fun invoke(id: String, language: String = "pt-BR"): Result<TouristSpot?> =
        repository.findPointById(id, language)
}
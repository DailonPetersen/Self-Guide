package com.selfguide.domain.usecase

import com.selfguide.domain.repository.SuggestionRepository
import com.selfguide.domain.repository.SuggestionResult

class SubmitSuggestionUseCase(
    private val repository: SuggestionRepository
) {
    suspend operator fun invoke(
        accessToken: String,
        userId: String,
        placeId: String,
        name: String,
        latitude: Double,
        longitude: Double
    ): SuggestionResult = repository.submitSuggestion(accessToken, userId, placeId, name, latitude, longitude)
}
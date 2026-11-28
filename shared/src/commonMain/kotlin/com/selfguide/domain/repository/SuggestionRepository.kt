package com.selfguide.domain.repository

enum class SuggestionResult {
    ALREADY_IN_GUIDE,
    CREATED,
    VOTED,
    ALREADY_VOTED,
    ERROR
}

interface SuggestionRepository {
    suspend fun submitSuggestion(
        accessToken: String,
        userId: String,
        placeId: String,
        name: String,
        latitude: Double,
        longitude: Double
    ): SuggestionResult
}
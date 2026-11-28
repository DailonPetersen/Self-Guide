package com.selfguide.data.remote

import com.selfguide.domain.repository.SuggestionResult

interface SuggestionRemoteDataSource {
    suspend fun sendSuggestion(
        accessToken: String,
        userId: String,
        placeId: String,
        name: String,
        latitude: Double,
        longitude: Double
    ): SuggestionResult
}
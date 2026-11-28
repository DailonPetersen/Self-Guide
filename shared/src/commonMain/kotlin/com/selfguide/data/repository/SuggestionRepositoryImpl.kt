package com.selfguide.data.repository

import com.selfguide.data.remote.SuggestionRemoteDataSource
import com.selfguide.domain.repository.SuggestionRepository
import com.selfguide.domain.repository.SuggestionResult

class SuggestionRepositoryImpl(
    private val remoteDataSource: SuggestionRemoteDataSource
) : SuggestionRepository {
    override suspend fun submitSuggestion(
        accessToken: String,
        userId: String,
        placeId: String,
        name: String,
        latitude: Double,
        longitude: Double
    ): SuggestionResult = remoteDataSource.sendSuggestion(accessToken, userId, placeId, name, latitude, longitude)
}
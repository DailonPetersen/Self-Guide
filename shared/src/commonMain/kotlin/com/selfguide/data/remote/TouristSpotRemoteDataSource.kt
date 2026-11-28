package com.selfguide.data.remote

import com.selfguide.data.model.TouristSpotDto

interface TouristSpotRemoteDataSource {
    suspend fun fetchNearbyPoints(
        userId: String,
        latitude: Double,
        longitude: Double,
        language: String
    ): List<TouristSpotDto>

    suspend fun fetchPointById(id: String, language: String): TouristSpotDto?

    suspend fun pushConsumption(userId: String, pointId: String)

    suspend fun verifyContentHash(userId: String, points: List<Pair<String, String>>): List<String>
}
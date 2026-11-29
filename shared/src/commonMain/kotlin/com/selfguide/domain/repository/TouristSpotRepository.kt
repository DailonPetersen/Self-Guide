package com.selfguide.domain.repository

import com.selfguide.domain.model.TouristSpot

interface TouristSpotRepository {
    suspend fun findNearbyPoints(
        userId: String,
        latitude: Double,
        longitude: Double,
        language: String = "pt-BR"
    ): Result<List<TouristSpot>>

    suspend fun findPointById(id: String, language: String = "pt-BR"): Result<TouristSpot?>

    /** Consumes the point in the local cache and returns the substitute promoted to its slot, if any. */
    suspend fun markAsConsumed(userId: String, pointId: String): Result<TouristSpot?>

    suspend fun syncConsumptionHistory(userId: String): Result<Int>

    suspend fun verifyContentHash(userId: String, points: List<Pair<String, String>>): Result<List<String>>
}
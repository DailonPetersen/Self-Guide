package com.selfguide.domain.repository

import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.TouristSpot

interface TouristSpotRepository {
    /**
     * Fetches the points around the position and replaces the local cache with them. With
     * [useCacheOnFailure], a failed fetch returns the cached points instead.
     */
    suspend fun findNearbyPoints(
        userId: String,
        latitude: Double,
        longitude: Double,
        language: String = "pt-BR",
        useCacheOnFailure: Boolean = true
    ): Result<List<TouristSpot>>

    /** Active, not consumed points of the local cache, without distance. */
    suspend fun getCachedPoints(): Result<List<TouristSpot>>

    suspend fun findPointById(id: String, language: String = "pt-BR"): Result<TouristSpot?>

    /** Consumes the point in the local cache and returns the substitute promoted to its slot, if any. */
    suspend fun markAsConsumed(userId: String, pointId: String): Result<TouristSpot?>

    /** Records in the local cache whether a version of the point audio is on the device. */
    suspend fun setAudioCached(pointId: String, version: AudioVersion, cached: Boolean): Result<Unit>

    /** Clears the audio marks of the cached points that are not in [pointIds]. */
    suspend fun clearAudioCachedExcept(pointIds: List<String>): Result<Unit>

    suspend fun syncConsumptionHistory(userId: String): Result<Int>

    suspend fun verifyContentHash(userId: String, points: List<Pair<String, String>>): Result<List<String>>
}
package com.selfguide.data.repository

import com.selfguide.data.local.TouristSpotLocalDataSource
import com.selfguide.data.mapper.toDomain
import com.selfguide.data.remote.TouristSpotRemoteDataSource
import com.selfguide.domain.model.TouristSpot
import com.selfguide.domain.repository.TouristSpotRepository

class TouristSpotRepositoryImpl(
    private val remoteDataSource: TouristSpotRemoteDataSource,
    private val localDataSource: TouristSpotLocalDataSource
) : TouristSpotRepository {

    override suspend fun findNearbyPoints(
        userId: String,
        latitude: Double,
        longitude: Double,
        language: String
    ): Result<List<TouristSpot>> = runCatching {
        val points = remoteDataSource.fetchNearbyPoints(userId, latitude, longitude, language).map { it.toDomain() }

        val localHashes = localDataSource.getLocalContentHashes().toMap()
        points.forEach { point ->
            val localHash = localHashes[point.id]
            if (localHash == null || localHash != (point.contentHash ?: "")) {
                localDataSource.invalidateByHash(point.id, point.contentHash ?: "")
            }
        }

        points
    }.recoverCatching {
        localDataSource.getActivePoints() + localDataSource.getSubstitutePoints()
    }

    override suspend fun findPointById(id: String, language: String): Result<TouristSpot?> =
        runCatching { remoteDataSource.fetchPointById(id, language)?.toDomain() }

    override suspend fun markAsConsumed(userId: String, pointId: String): Result<Unit> =
        runCatching { localDataSource.getPendingSyncPointIds() }

    override suspend fun syncConsumptionHistory(userId: String): Result<Int> = runCatching {
        val pendingIds = localDataSource.getPendingSyncPointIds()
        if (pendingIds.isEmpty()) return@runCatching 0

        var synced = 0
        for (pointId in pendingIds) {
            try {
                remoteDataSource.pushConsumption(userId, pointId)
                localDataSource.markSynced(pointId)
                synced++
            } catch (e: Exception) {
                // keep remaining points for the next sync attempt
            }
        }
        synced
    }

    override suspend fun verifyContentHash(
        userId: String,
        points: List<Pair<String, String>>
    ): Result<List<String>> = runCatching {
        remoteDataSource.verifyContentHash(userId, points)
    }.recoverCatching { emptyList() }
}
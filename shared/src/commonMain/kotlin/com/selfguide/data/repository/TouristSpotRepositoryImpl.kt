package com.selfguide.data.repository

import com.selfguide.data.local.TouristSpotLocalDataSource
import com.selfguide.data.mapper.toDomain
import com.selfguide.data.remote.TouristSpotRemoteDataSource
import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.TouristSpot
import com.selfguide.domain.repository.TouristSpotRepository
import com.selfguide.platform.debugUserId
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt

class TouristSpotRepositoryImpl(
    private val remoteDataSource: TouristSpotRemoteDataSource,
    private val localDataSource: TouristSpotLocalDataSource
) : TouristSpotRepository {

    override suspend fun findNearbyPoints(
        userId: String,
        latitude: Double,
        longitude: Double,
        language: String,
        useCacheOnFailure: Boolean
    ): Result<List<TouristSpot>> = runCatching {
        val points = remoteDataSource.fetchNearbyPoints(userId, latitude, longitude, language).map { it.toDomain() }
        localDataSource.savePoints(points)
    }.recoverCatching { error ->
        // A cancelled fetch is not a failed one: the cache must not answer for it.
        if (error is CancellationException) throw error
        val cached = localDataSource.getActivePoints() + localDataSource.getSubstitutePoints()
        if (!useCacheOnFailure || cached.isEmpty()) throw error
        cached.map { it.copy(distanceMeters = distanceInMeters(latitude, longitude, it.latitude, it.longitude)) }
    }

    override suspend fun getCachedPoints(): Result<List<TouristSpot>> =
        runCatching { localDataSource.getActivePoints() }

    override suspend fun findPointById(id: String, language: String): Result<TouristSpot?> =
        runCatching { localDataSource.getPointById(id) }

    override suspend fun markAsConsumed(userId: String, pointId: String): Result<TouristSpot?> =
        runCatching { localDataSource.consume(pointId) }

    override suspend fun setAudioCached(pointId: String, version: AudioVersion, cached: Boolean): Result<Unit> =
        runCatching { localDataSource.setAudioCached(pointId, version, cached) }

    override suspend fun clearAudioCachedExcept(pointIds: List<String>): Result<Unit> =
        runCatching { localDataSource.clearAudioCachedExcept(pointIds) }

    override suspend fun syncConsumptionHistory(userId: String): Result<Int> = runCatching {
        // The debug test user is local only: its history is never sent to the backend.
        if (userId == debugUserId) return@runCatching 0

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

private const val EARTH_RADIUS_METERS = 6_371_000.0

/** Great-circle distance, used when the backend cannot be reached. */
private fun distanceInMeters(fromLat: Double, fromLng: Double, toLat: Double, toLng: Double): Long {
    val radians = PI / 180
    val a = sin((toLat - fromLat) * radians / 2).pow(2) +
        cos(fromLat * radians) * cos(toLat * radians) * sin((toLng - fromLng) * radians / 2).pow(2)
    return (2 * EARTH_RADIUS_METERS * asin(sqrt(a))).roundToLong()
}

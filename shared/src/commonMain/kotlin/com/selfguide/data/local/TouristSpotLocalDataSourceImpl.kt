package com.selfguide.data.local

import com.selfguide.data.mapper.toDomain
import com.selfguide.data.mapper.toEntity
import com.selfguide.database.LocalDatabase
import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.TouristSpot
import kotlin.time.Clock

private const val CONSUMED = "consumido"
private const val ACTIVE_SLOTS = 20

class TouristSpotLocalDataSourceImpl(
    private val localDb: LocalDatabase?
) : TouristSpotLocalDataSource {

    override fun getActivePoints(): List<TouristSpot> =
        localDb?.pontoLocalQueries?.activePoints()?.executeAsList()?.map { it.toDomain() } ?: emptyList()

    override fun getSubstitutePoints(): List<TouristSpot> =
        localDb?.pontoLocalQueries?.substitutes()?.executeAsList()?.map { it.toDomain() } ?: emptyList()

    override fun getPointById(id: String): TouristSpot? =
        localDb?.pontoLocalQueries?.pointById(id)?.executeAsOneOrNull()?.toDomain()

    override fun savePoints(points: List<TouristSpot>): List<TouristSpot> {
        val queries = localDb?.pontoLocalQueries ?: return points
        val cachedAt = Clock.System.now().toEpochMilliseconds().toString()
        return queries.transactionWithResult {
            val previous = queries.allPoints().executeAsList().associateBy { it.id }
            // The server does not know about local consumption (no history sync),
            // so consumed points are filtered here and substitutes take their slots.
            val available = points
                .filter { previous[it.id]?.status_consumo != CONSUMED }
                .sortedBy { it.rank }
                .mapIndexed { index, point -> point.copy(isActive = index < ACTIVE_SLOTS) }
            queries.deleteNotConsumed()
            available.forEach { queries.insertOrReplace(it.toEntity(previous[it.id], cachedAt)) }
            available
        }
    }

    override fun consume(pointId: String): TouristSpot? {
        val queries = localDb?.pontoLocalQueries ?: return null
        return queries.transactionWithResult {
            // Only an active, not yet consumed point frees a slot for a substitute.
            val released = queries.activePoints().executeAsList().find { it.id == pointId }
            queries.markConsumed(pointId)
            val substitute = released?.let { queries.nextSubstitute().executeAsOneOrNull() }
            if (released == null || substitute == null) {
                null
            } else {
                queries.moveSubstituteToActive(rank = released.rank, id = substitute.id)
                substitute.toDomain().copy(rank = released.rank, isActive = true)
            }
        }
    }

    override fun getLocalContentHashes(): List<Pair<String, String>> =
        localDb?.pontoLocalQueries?.localContent()?.executeAsList()?.map { it.id to it.content_hash } ?: emptyList()

    override fun getPendingSyncPointIds(): List<String> =
        localDb?.pontoLocalQueries?.pendingSync()?.executeAsList()?.map { it.id } ?: emptyList()

    override fun markSynced(pointId: String) {
        localDb?.pontoLocalQueries?.markSynced(pointId)
    }

    override fun setAudioCached(pointId: String, version: AudioVersion, cached: Boolean) {
        val queries = localDb?.pontoLocalQueries ?: return
        val value = if (cached) 1L else 0L
        val now = Clock.System.now().toEpochMilliseconds().toString()
        when (version) {
            AudioVersion.FAST -> queries.setQuickAudioCached(cached = value, cachedAt = now, id = pointId)
            AudioVersion.FULL -> queries.setFullAudioCached(cached = value, cachedAt = now, id = pointId)
        }
    }

    override fun clearAudioCachedExcept(pointIds: List<String>) {
        localDb?.pontoLocalQueries?.clearAudioCachedExcept(pointIds)
    }
}
package com.selfguide.data.local

import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.TouristSpot

interface TouristSpotLocalDataSource {
    fun getActivePoints(): List<TouristSpot>
    fun getSubstitutePoints(): List<TouristSpot>
    fun getPointById(id: String): TouristSpot?

    /**
     * Replaces the cache with [points], keeping consumed rows. Returns [points]
     * without the locally consumed ones, with `isActive` recalculated.
     */
    fun savePoints(points: List<TouristSpot>): List<TouristSpot>

    /** Marks the point as consumed and returns the substitute that took its slot, if any. */
    fun consume(pointId: String): TouristSpot?
    fun getLocalContentHashes(): List<Pair<String, String>>
    fun getPendingSyncPointIds(): List<String>
    fun markSynced(pointId: String)
    fun setAudioCached(pointId: String, version: AudioVersion, cached: Boolean)
    fun clearAudioCachedExcept(pointIds: List<String>)
}
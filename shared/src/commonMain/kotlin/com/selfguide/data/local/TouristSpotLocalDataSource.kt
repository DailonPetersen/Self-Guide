package com.selfguide.data.local

import com.selfguide.domain.model.TouristSpot

interface TouristSpotLocalDataSource {
    fun getActivePoints(): List<TouristSpot>
    fun getSubstitutePoints(): List<TouristSpot>
    fun getLocalContentHashes(): List<Pair<String, String>>
    fun invalidateByHash(pointId: String, newHash: String)
    fun getPendingSyncPointIds(): List<String>
    fun markSynced(pointId: String)
}
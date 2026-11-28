package com.selfguide.geofence

import com.selfguide.domain.model.TouristSpot
import kotlinx.coroutines.flow.Flow

interface GeofenceOrchestrator {
    suspend fun initialize(
        position: Coordinates,
        userId: String,
        language: String
    ): InitializationResult

    suspend fun markConsumed(
        pointId: String,
        userId: String
    ): SubstitutionResult

    suspend fun recalculateOnMovement(
        newPosition: Coordinates,
        userId: String,
        language: String
    ): InitializationResult

    fun onGeofenceEnter(pointId: String)

    fun onGeofenceExit(pointId: String)

    suspend fun syncPending(userId: String)

    val currentState: Flow<GeofenceState>
}

data class Coordinates(val latitude: Double, val longitude: Double)

data class GeofenceState(
    val activePoints: List<TouristSpot>,
    val substitutePoints: List<TouristSpot>,
    val pendingSync: List<String>,
    val lastPosition: Coordinates
)

data class InitializationResult(
    val success: Boolean,
    val registeredPoints: Int,
    val error: String? = null
)

data class SubstitutionResult(
    val removedPointId: String,
    val insertedPointId: String?,
    val syncedRemotely: Boolean
)
package com.selfguide.domain.model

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

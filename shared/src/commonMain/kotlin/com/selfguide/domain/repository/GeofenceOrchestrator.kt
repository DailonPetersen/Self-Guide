package com.selfguide.domain.repository

import com.selfguide.domain.model.Coordinates
import com.selfguide.domain.model.GeofenceState
import com.selfguide.domain.model.InitializationResult
import com.selfguide.domain.model.SubstitutionResult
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

    /** Removes every registered geofence, the macro one included, and forgets the registered points. */
    suspend fun stop()

    suspend fun syncPending(userId: String)

    /** `false` when the latest registration may be missing or outdated, so it must be redone. */
    val isRegistrationValid: Boolean

    val currentState: Flow<GeofenceState>
}

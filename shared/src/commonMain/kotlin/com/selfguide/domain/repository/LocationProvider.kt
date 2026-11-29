package com.selfguide.domain.repository

import com.selfguide.domain.model.Coordinates

interface LocationProvider {

    /** Precise location, needed by geofences. */
    fun hasLocationPermission(): Boolean

    fun hasBackgroundLocationPermission(): Boolean

    /** `null` when the permission is missing or no position can be obtained. */
    suspend fun currentPosition(): Coordinates?
}

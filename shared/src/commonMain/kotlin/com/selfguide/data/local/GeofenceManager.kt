package com.selfguide.data.local

import com.selfguide.domain.model.TouristSpot

expect class GeofenceManager {
    fun startTracking(userId: String, points: List<TouristSpot>)

    fun stopTracking()

    fun dispose()
}
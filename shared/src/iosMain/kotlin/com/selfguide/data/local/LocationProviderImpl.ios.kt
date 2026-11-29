package com.selfguide.data.local

import com.selfguide.domain.model.Coordinates
import com.selfguide.domain.repository.LocationProvider

// iOS has no location flow yet: reports no permission.
class LocationProviderImpl : LocationProvider {
    override fun hasLocationPermission(): Boolean = false
    override fun hasBackgroundLocationPermission(): Boolean = false
    override suspend fun currentPosition(): Coordinates? = null
}

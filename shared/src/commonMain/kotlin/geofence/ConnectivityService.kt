package com.selfguide.geofence

import kotlinx.coroutines.flow.Flow

expect class ConnectivityService {
    val isConnected: Flow<Boolean>
    fun startMonitoring()
    fun stopMonitoring()
}

package com.selfguide.data.local

import kotlinx.coroutines.flow.Flow

expect class ConnectivityService {
    val isConnected: Flow<Boolean>
    fun startMonitoring()
    fun stopMonitoring()
}

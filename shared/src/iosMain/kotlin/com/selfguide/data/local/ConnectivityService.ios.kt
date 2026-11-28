package com.selfguide.data.local

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import platform.Network.NWPathMonitor
import platform.Network.NWPathStatusSatisfied
import platform.darwin.dispatch_get_main_queue

actual class ConnectivityService {
    private var monitor: NWPathMonitor? = null

    actual val isConnected: Flow<Boolean> = callbackFlow {
        val pathMonitor = NWPathMonitor()
        monitor = pathMonitor

        pathMonitor.setPathUpdateHandler { path ->
            trySend(path.status == NWPathStatusSatisfied)
        }

        pathMonitor.setQueue(dispatch_get_main_queue())
        pathMonitor.start()
        trySend(false)

        awaitClose {
            pathMonitor.cancel()
            monitor = null
        }
    }.distinctUntilChanged()

    actual fun startMonitoring() {
        if (monitor == null) {
            val pathMonitor = NWPathMonitor()
            monitor = pathMonitor
            pathMonitor.setPathUpdateHandler { path ->
            }
            pathMonitor.setQueue(dispatch_get_main_queue())
            pathMonitor.start()
        }
    }

    actual fun stopMonitoring() {
        monitor?.cancel()
        monitor = null
    }
}

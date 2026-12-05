package com.selfguide.android

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.selfguide.data.local.GeofenceOrchestratorImpl
import com.selfguide.di.getKoinApplication

// May be what starts the process: SelfGuideApplication has already set up Koin by then.
// The event is read by the orchestrator, the only owner of the geofence APIs.
class GeofenceBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val orchestrator = getKoinApplication().koin.get<GeofenceOrchestratorImpl>()
        val pendingResult = goAsync()
        orchestrator.handleSystemEvent(intent) { pendingResult.finish() }
    }
}

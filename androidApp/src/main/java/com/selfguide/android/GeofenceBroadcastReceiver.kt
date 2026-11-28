package com.selfguide.android

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import com.selfguide.geofence.GeofenceOrchestratorHolder

class GeofenceBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent == null) return

        val geofencingEvent = GeofencingEvent.fromIntent(intent) ?: return
        if (geofencingEvent.hasError()) {
            Log.e("Geofence", "Geofencing event error: ${geofencingEvent.errorCode}")
            return
        }

        val transition = geofencingEvent.geofenceTransition
        val orchestrator = GeofenceOrchestratorHolder.orchestrator
        val triggeringGeofences = geofencingEvent.triggeringGeofences ?: return

        if (transition == Geofence.GEOFENCE_TRANSITION_ENTER) {
            triggeringGeofences.forEach { geofence ->
                Log.d("Geofence", "Entered geofence for point: ${geofence.requestId}")
                orchestrator?.onGeofenceEnter(geofence.requestId)
            }
        } else if (transition == Geofence.GEOFENCE_TRANSITION_EXIT) {
            triggeringGeofences.forEach { geofence ->
                Log.d("Geofence", "Exited geofence for point: ${geofence.requestId}")
                orchestrator?.onGeofenceExit(geofence.requestId)
            }
        }
    }
}

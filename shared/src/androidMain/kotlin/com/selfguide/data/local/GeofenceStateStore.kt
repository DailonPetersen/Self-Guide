package com.selfguide.data.local

import android.content.Context

private const val ENABLED_KEY = "enabled"
private const val NOTIFIED_KEY = "notified_points"

/** What the geofence orchestrator must remember across processes. */
internal class GeofenceStateStore(context: Context) {

    private val prefs = context.getSharedPreferences("geofence_state", Context.MODE_PRIVATE)

    /** `false` until the first registration and after a stop: system events are then ignored. */
    var enabled: Boolean
        get() = prefs.getBoolean(ENABLED_KEY, false)
        set(value) = prefs.edit().putBoolean(ENABLED_KEY, value).apply()

    /** Points already announced during the current stay inside their radius. */
    private var notified: Set<String>
        get() = prefs.getStringSet(NOTIFIED_KEY, emptySet()).orEmpty().toSet()
        set(value) = prefs.edit().putStringSet(NOTIFIED_KEY, value).apply()

    fun isNotified(pointId: String): Boolean = pointId in notified

    fun markNotified(pointId: String) {
        notified = notified + pointId
    }

    fun unmarkNotified(pointId: String) {
        notified = notified - pointId
    }

    fun keepNotified(pointIds: Set<String>) {
        notified = notified.intersect(pointIds)
    }
}

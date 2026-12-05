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

    // The set is read and written back, from concurrent events: every change is synchronized.

    /** Marks the point as announced; `false` when it already was. */
    @Synchronized
    fun claimNotification(pointId: String): Boolean {
        if (pointId in notified) return false
        notified = notified + pointId
        return true
    }

    @Synchronized
    fun unmarkNotified(pointId: String) {
        notified = notified - pointId
    }

    @Synchronized
    fun keepNotified(pointIds: Set<String>) {
        notified = notified.intersect(pointIds)
    }
}

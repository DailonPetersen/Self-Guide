package com.selfguide.presentation.ui.permissions

/** Shows the system permission prompts; implemented by the platform host (the Android activity). */
interface PermissionRequester {
    fun requestLocation(onResult: (granted: Boolean) -> Unit)

    /** Separate step, only valid after the location permission was granted. */
    fun requestBackgroundLocation(onResult: (granted: Boolean) -> Unit)

    fun requestNotifications(onResult: (granted: Boolean) -> Unit)
}

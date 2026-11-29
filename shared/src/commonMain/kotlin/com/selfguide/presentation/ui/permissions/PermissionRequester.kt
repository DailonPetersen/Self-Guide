package com.selfguide.presentation.ui.permissions

/** Shows the system permission prompts; implemented by the platform host (the Android activity). */
interface PermissionRequester {
    /** Always `true` where notifications need no runtime permission. */
    fun hasNotificationPermission(): Boolean

    fun requestLocation(onResult: (PermissionResult) -> Unit)

    /** Separate step, only valid after the location permission was granted. */
    fun requestBackgroundLocation(onResult: (PermissionResult) -> Unit)

    fun requestNotifications(onResult: (PermissionResult) -> Unit)
}

enum class PermissionResult {
    GRANTED,
    DENIED,

    /** Denied without the system showing a prompt: only the app settings can change it. */
    BLOCKED
}

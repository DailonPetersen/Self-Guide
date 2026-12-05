package com.selfguide.presentation.ui.permissions

sealed interface AutoAlertsIntent {
    /** Sent on start and when the app returns to the foreground. */
    data class Refresh(val notificationsGranted: Boolean) : AutoAlertsIntent
    data object Enable : AutoAlertsIntent
    data object ConfirmBackgroundExplanation : AutoAlertsIntent
    data object SkipBackgroundLocation : AutoAlertsIntent
    data object DismissBackgroundExplanation : AutoAlertsIntent
    data class BackgroundLocationResult(val result: PermissionResult) : AutoAlertsIntent
    data class NotificationsResult(val result: PermissionResult) : AutoAlertsIntent
}

package com.selfguide.presentation.ui.permissions

sealed interface AutoAlertsEffect {
    data object RequestBackgroundLocation : AutoAlertsEffect
    data object RequestNotifications : AutoAlertsEffect
    data object OpenSettings : AutoAlertsEffect
}

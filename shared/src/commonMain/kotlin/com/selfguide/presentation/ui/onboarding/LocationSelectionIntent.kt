package com.selfguide.presentation.ui.onboarding

sealed interface LocationSelectionIntent {
    data object RequestCurrentLocation : LocationSelectionIntent
    data object DismissPermissionDialog : LocationSelectionIntent
    data object ConfirmPermission : LocationSelectionIntent
    data class LocationPermissionResult(val granted: Boolean) : LocationSelectionIntent
    data object ConfirmBackgroundPermission : LocationSelectionIntent
    data object SkipBackgroundPermission : LocationSelectionIntent
    data object BackgroundPermissionResult : LocationSelectionIntent
    data object NotificationPermissionResult : LocationSelectionIntent
    data object SelectCity : LocationSelectionIntent
}

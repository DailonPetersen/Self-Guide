package com.selfguide.presentation.ui.onboarding

sealed interface LocationSelectionIntent {
    data object RequestCurrentLocation : LocationSelectionIntent
    data object DismissPermissionDialog : LocationSelectionIntent
    data object ConfirmPermission : LocationSelectionIntent
    data object SelectCity : LocationSelectionIntent
}

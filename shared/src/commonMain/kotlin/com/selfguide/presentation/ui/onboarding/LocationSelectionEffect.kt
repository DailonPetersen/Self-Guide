package com.selfguide.presentation.ui.onboarding

sealed interface LocationSelectionEffect {
    data object RequestLocationPermission : LocationSelectionEffect
    data object RequestBackgroundPermission : LocationSelectionEffect
    data object RequestNotificationPermission : LocationSelectionEffect

    /** The GPS path ended, whether or not the permissions were granted. */
    data object UseCurrentLocation : LocationSelectionEffect
    data object SelectCity : LocationSelectionEffect
}

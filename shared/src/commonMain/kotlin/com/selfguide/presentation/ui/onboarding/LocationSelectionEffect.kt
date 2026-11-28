package com.selfguide.presentation.ui.onboarding

sealed interface LocationSelectionEffect {
    data object UseCurrentLocation : LocationSelectionEffect
    data object SelectCity : LocationSelectionEffect
}

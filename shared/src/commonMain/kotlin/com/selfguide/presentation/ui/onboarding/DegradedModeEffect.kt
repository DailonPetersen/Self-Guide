package com.selfguide.presentation.ui.onboarding

sealed interface DegradedModeEffect {
    data object OpenSettings : DegradedModeEffect
}

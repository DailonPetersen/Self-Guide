package com.selfguide.presentation.ui.onboarding

sealed interface DegradedModeIntent {
    data object OpenSettings : DegradedModeIntent
}

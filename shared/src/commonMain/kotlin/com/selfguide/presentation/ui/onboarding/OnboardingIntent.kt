package com.selfguide.presentation.ui.onboarding

sealed interface OnboardingIntent {
    // The pages are built by the screen from the localized strings, so it tells how many there are.
    data class Advance(val totalPages: Int) : OnboardingIntent
}

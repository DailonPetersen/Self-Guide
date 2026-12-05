package com.selfguide.presentation.ui.home

sealed interface HomeIntent {
    /** Sent on start, after the onboarding and when the app returns to the foreground. */
    data object Refresh : HomeIntent
}

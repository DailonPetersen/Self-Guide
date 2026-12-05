package com.selfguide.presentation.ui.onboarding

data class LocationSelectionUiState(
    /** Explanation shown before a system prompt; `null` when there is none. */
    val dialog: LocationDialog? = null
)

enum class LocationDialog {
    LOCATION,
    BACKGROUND_LOCATION
}

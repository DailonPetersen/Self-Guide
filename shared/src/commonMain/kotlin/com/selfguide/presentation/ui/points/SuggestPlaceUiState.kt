package com.selfguide.presentation.ui.points

import com.selfguide.domain.model.PlaceSuggestion

data class SuggestPlaceUiState(
    val query: String = "",
    val suggestions: List<PlaceSuggestion> = emptyList(),
    val isSearching: Boolean = false,
    val isSubmitting: Boolean = false,
    val message: SuggestPlaceMessage? = null
)

enum class SuggestPlaceMessage {
    SIGN_IN_AGAIN,
    LOCATION_UNAVAILABLE,
    ALREADY_IN_GUIDE,
    CREATED,
    VOTED,
    ALREADY_VOTED,
    SEND_FAILED
}

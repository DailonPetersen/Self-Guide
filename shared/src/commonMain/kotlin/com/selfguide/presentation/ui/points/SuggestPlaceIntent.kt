package com.selfguide.presentation.ui.points

import com.selfguide.domain.model.PlaceSuggestion

sealed interface SuggestPlaceIntent {
    data class ChangeQuery(val query: String) : SuggestPlaceIntent
    data class SelectPlace(
        val place: PlaceSuggestion,
        val userId: String?,
        val accessToken: String?
    ) : SuggestPlaceIntent
}

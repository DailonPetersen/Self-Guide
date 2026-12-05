package com.selfguide.presentation.ui.city

import com.selfguide.domain.model.City
import com.selfguide.domain.model.PlaceSuggestion
import com.selfguide.domain.model.TouristSpot

data class CitySearchUiState(
    val query: String = "",
    val suggestions: List<PlaceSuggestion> = emptyList(),
    /** City whose points are shown or being loaded. */
    val city: City? = null,
    val points: List<TouristSpot> = emptyList(),
    /** The details of a tapped suggestion are being fetched. */
    val isResolvingCity: Boolean = false,
    val isLoadingPoints: Boolean = false,
    /** Kept apart from [error], so a later search does not hide it; only a new load clears it. */
    val pointsFailed: Boolean = false,
    /** Failure of the search or of the tapped suggestion. */
    val error: CitySearchError? = null
)

enum class CitySearchError {
    SEARCH_FAILED,
    NO_CITY_FOUND,
    CITY_UNAVAILABLE
}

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
    val isLoading: Boolean = false,
    val error: CitySearchError? = null
)

enum class CitySearchError {
    SEARCH_FAILED,
    NO_CITY_FOUND,
    CITY_UNAVAILABLE,
    POINTS_FAILED
}

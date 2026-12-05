package com.selfguide.presentation.ui.city

import com.selfguide.domain.model.PlaceSuggestion

sealed interface CitySearchIntent {
    data class ChangeQuery(val query: String) : CitySearchIntent
    data class SelectCity(val suggestion: PlaceSuggestion) : CitySearchIntent
    data object RetryPoints : CitySearchIntent
}

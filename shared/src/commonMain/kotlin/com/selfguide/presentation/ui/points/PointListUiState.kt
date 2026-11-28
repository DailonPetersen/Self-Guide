package com.selfguide.presentation.ui.points

import com.selfguide.domain.model.TouristSpot

data class PointListUiState(
    val isLoading: Boolean = false,
    /** `null` until a load succeeds; empty means no nearby points. */
    val points: List<TouristSpot>? = null,
    val errorMessage: String? = null
)

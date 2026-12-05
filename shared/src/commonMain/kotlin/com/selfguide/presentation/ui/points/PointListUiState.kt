package com.selfguide.presentation.ui.points

import com.selfguide.domain.model.TouristSpot

data class PointListUiState(
    val points: List<TouristSpot> = emptyList(),
    /** No points yet and the geofence start has not finished. */
    val isLoading: Boolean = true,
    /** The start failed and the cache has nothing to show. */
    val loadFailed: Boolean = false
)

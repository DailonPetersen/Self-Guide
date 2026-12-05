package com.selfguide.presentation.ui.points

import com.selfguide.domain.model.TouristSpot

data class PointDetailUiState(
    val isLoading: Boolean = true,
    /** `null` after loading means the point is not in the local cache. */
    val point: TouristSpot? = null,
    /** From the registered points; `null` when unknown (the cache has no distance). */
    val distanceMeters: Long? = null,
    val canConsume: Boolean = false,
    val isConsuming: Boolean = false,
    val consumeFailed: Boolean = false,
    val showReportSheet: Boolean = false
)

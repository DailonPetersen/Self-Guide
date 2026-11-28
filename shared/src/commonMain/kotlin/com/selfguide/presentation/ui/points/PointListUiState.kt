package com.selfguide.presentation.ui.points

import com.selfguide.domain.model.TouristSpot

sealed class PointListUiState {
    data object Idle : PointListUiState()
    data object Loading : PointListUiState()
    data class Success(val points: List<TouristSpot>) : PointListUiState()
    data class Error(val message: String) : PointListUiState()
}
package com.selfguide.presentation.ui.points

import com.selfguide.domain.usecase.FindNearbyPointsUseCase
import com.selfguide.presentation.mvi.MviViewModel
import kotlinx.coroutines.launch

class PointListViewModel(
    private val findNearbyPointsUseCase: FindNearbyPointsUseCase
) : MviViewModel<PointListUiState, PointListIntent, Nothing>(PointListUiState()) {

    override fun onIntent(intent: PointListIntent) {
        when (intent) {
            is PointListIntent.LoadPoints -> loadPoints(intent)
        }
    }

    private fun loadPoints(intent: PointListIntent.LoadPoints) {
        scope.launch {
            updateState { PointListUiState(isLoading = true) }
            val result = findNearbyPointsUseCase(intent.userId, intent.latitude, intent.longitude, intent.language)
            val newState = result.fold(
                onSuccess = { PointListUiState(points = it) },
                onFailure = { PointListUiState(errorMessage = it.message ?: "Unknown error") }
            )
            updateState { newState }
        }
    }
}

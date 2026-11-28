package com.selfguide.presentation.ui.points

import com.selfguide.domain.usecase.FindNearbyPointsUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PointListViewModel(
    private val findNearbyPointsUseCase: FindNearbyPointsUseCase
) {
    private val _uiState = MutableStateFlow<PointListUiState>(PointListUiState.Idle)
    val uiState: StateFlow<PointListUiState> = _uiState.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun loadPoints(userId: String, latitude: Double, longitude: Double, language: String = "pt-BR") {
        scope.launch {
            _uiState.value = PointListUiState.Loading
            val result = findNearbyPointsUseCase(userId, latitude, longitude, language)
            _uiState.value = result.fold(
                onSuccess = { PointListUiState.Success(it) },
                onFailure = { PointListUiState.Error(it.message ?: "Unknown error") }
            )
        }
    }

    fun clear() {
        scope.cancel()
    }
}
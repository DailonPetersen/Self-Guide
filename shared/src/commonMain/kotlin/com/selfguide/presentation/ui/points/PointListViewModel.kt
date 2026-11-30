package com.selfguide.presentation.ui.points

import com.selfguide.domain.repository.GeofenceOrchestrator
import com.selfguide.domain.usecase.GetCachedPointsUseCase
import com.selfguide.domain.usecase.StartGeofencingUseCase
import com.selfguide.platform.debugUserId
import com.selfguide.presentation.mvi.MviViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * GPS list: follows the active points of the orchestrator. The start itself is triggered by the
 * home resolution; this screen only retries it.
 */
class PointListViewModel(
    private val orchestrator: GeofenceOrchestrator,
    private val startGeofencing: StartGeofencingUseCase,
    private val getCachedPoints: GetCachedPointsUseCase
) : MviViewModel<PointListUiState, PointListIntent, Nothing>(PointListUiState()) {

    // There is no login yet: only the debug build has a user.
    private val userId = debugUserId

    init {
        if (userId == null) {
            updateState { PointListUiState(isLoading = false) }
        } else {
            observePoints()
        }
    }

    override fun onIntent(intent: PointListIntent) {
        when (intent) {
            PointListIntent.Retry -> retry()
        }
    }

    private fun observePoints() {
        scope.launch {
            combine(orchestrator.currentState, startGeofencing.lastResult) { state, result -> state to result }
                .collectLatest { (state, result) ->
                    var points = state.activePoints
                    if (points.isEmpty()) {
                        // A start that ended without points in memory (no position, for instance)
                        // may still have the cache to show. While another start runs, e.g. on every
                        // return to the app, what is already on screen stays there.
                        points = if (result != null) getCachedPoints() else uiState.value.points
                    }
                    updateState {
                        PointListUiState(
                            points = points.sortedBy { it.rank },
                            isLoading = points.isEmpty() && result == null,
                            loadFailed = points.isEmpty() && result?.success == false
                        )
                    }
                }
        }
    }

    private fun retry() {
        val userId = userId ?: return
        scope.launch { startGeofencing(userId) }
    }
}

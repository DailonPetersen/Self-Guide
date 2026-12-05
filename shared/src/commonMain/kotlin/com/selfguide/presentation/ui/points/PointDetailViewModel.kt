package com.selfguide.presentation.ui.points

import com.selfguide.domain.repository.GeofenceOrchestrator
import com.selfguide.domain.usecase.GetPointByIdUseCase
import com.selfguide.platform.debugUserId
import com.selfguide.presentation.mvi.MviViewModel
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private const val CONSUMED_STATUS = "consumido"

class PointDetailViewModel(
    private val pointId: String,
    private val getPointById: GetPointByIdUseCase,
    private val orchestrator: GeofenceOrchestrator
) : MviViewModel<PointDetailUiState, PointDetailIntent, PointDetailEffect>(PointDetailUiState()) {

    // There is no login yet: only the debug build has a user.
    private val userId = debugUserId

    init {
        loadPoint()
        observeDistance()
    }

    override fun onIntent(intent: PointDetailIntent) {
        when (intent) {
            PointDetailIntent.MarkConsumed -> markConsumed()
            PointDetailIntent.OpenReport -> updateState { it.copy(showReportSheet = true) }
            PointDetailIntent.DismissReport -> updateState { it.copy(showReportSheet = false) }
            PointDetailIntent.SubmitReport -> {
                emitEffect(PointDetailEffect.ReportIssue)
                updateState { it.copy(showReportSheet = false) }
            }
        }
    }

    private fun loadPoint() {
        scope.launch {
            val point = getPointById(pointId).getOrNull()
            // The only lock for entries by id, e.g. a notification tap. Literal reading of the
            // plan's decision 6, still to be confirmed by the user.
            if (point?.isPremium == true) {
                emitEffect(PointDetailEffect.Locked)
                return@launch
            }
            updateState {
                it.copy(
                    isLoading = false,
                    point = point,
                    canConsume = userId != null && point != null && point.status != CONSUMED_STATUS
                )
            }
        }
    }

    // May arrive after the point, when the screen opens before the geofences are initialized.
    private fun observeDistance() {
        scope.launch {
            orchestrator.currentState
                .map { state -> (state.activePoints + state.substitutePoints).find { it.id == pointId } }
                .map { it?.distanceMeters }
                .collect { distance -> updateState { it.copy(distanceMeters = distance) } }
        }
    }

    // Goes through the orchestrator, which owns the geofences and the substitution.
    private fun markConsumed() {
        val userId = userId ?: return
        if (!uiState.value.canConsume || uiState.value.isConsuming) return
        updateState { it.copy(isConsuming = true, consumeFailed = false) }
        scope.launch {
            try {
                orchestrator.markConsumed(pointId, userId)
                emitEffect(PointDetailEffect.Consumed)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Mark consumed failed: ${e.message}")
                updateState { it.copy(isConsuming = false, consumeFailed = true) }
            }
        }
    }
}

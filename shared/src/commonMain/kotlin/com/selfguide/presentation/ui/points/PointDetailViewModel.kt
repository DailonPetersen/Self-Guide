package com.selfguide.presentation.ui.points

import com.selfguide.presentation.mvi.MviViewModel

class PointDetailViewModel :
    MviViewModel<PointDetailUiState, PointDetailIntent, PointDetailEffect>(PointDetailUiState()) {

    override fun onIntent(intent: PointDetailIntent) {
        when (intent) {
            PointDetailIntent.MarkConsumed -> emitEffect(PointDetailEffect.MarkConsumed)
            PointDetailIntent.OpenReport -> updateState { it.copy(showReportSheet = true) }
            PointDetailIntent.DismissReport -> updateState { it.copy(showReportSheet = false) }
            PointDetailIntent.SubmitReport -> {
                emitEffect(PointDetailEffect.ReportIssue)
                updateState { it.copy(showReportSheet = false) }
            }
        }
    }
}

package com.selfguide.presentation.ui.points

import com.selfguide.presentation.mvi.MviViewModel

class ReportIssueViewModel :
    MviViewModel<ReportIssueUiState, ReportIssueIntent, ReportIssueEffect>(ReportIssueUiState()) {

    override fun onIntent(intent: ReportIssueIntent) {
        when (intent) {
            is ReportIssueIntent.SelectCategory -> updateState { it.copy(selectedCategory = intent.category) }
            is ReportIssueIntent.ChangeNotes -> updateState { it.copy(notes = intent.notes) }
            ReportIssueIntent.Submit -> submit()
        }
    }

    // Sending the report is up to whoever opens the sheet.
    private fun submit() {
        val state = uiState.value
        val category = state.selectedCategory ?: return
        emitEffect(ReportIssueEffect.Submit(category, state.notes.ifBlank { null }))
    }
}

package com.selfguide.presentation.ui.onboarding

import com.selfguide.presentation.mvi.MviViewModel

class DegradedModeViewModel :
    MviViewModel<DegradedModeUiState, DegradedModeIntent, DegradedModeEffect>(DegradedModeUiState) {

    override fun onIntent(intent: DegradedModeIntent) {
        when (intent) {
            DegradedModeIntent.OpenSettings -> emitEffect(DegradedModeEffect.OpenSettings)
        }
    }
}

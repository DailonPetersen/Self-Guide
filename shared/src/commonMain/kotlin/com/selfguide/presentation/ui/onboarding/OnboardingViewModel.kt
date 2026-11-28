package com.selfguide.presentation.ui.onboarding

import com.selfguide.presentation.mvi.MviViewModel

class OnboardingViewModel :
    MviViewModel<OnboardingUiState, OnboardingIntent, OnboardingEffect>(OnboardingUiState()) {

    override fun onIntent(intent: OnboardingIntent) {
        when (intent) {
            is OnboardingIntent.Advance -> advance(intent.totalPages)
        }
    }

    private fun advance(totalPages: Int) {
        if (uiState.value.currentPage < totalPages - 1) {
            updateState { it.copy(currentPage = it.currentPage + 1) }
        } else {
            emitEffect(OnboardingEffect.Finished)
        }
    }
}

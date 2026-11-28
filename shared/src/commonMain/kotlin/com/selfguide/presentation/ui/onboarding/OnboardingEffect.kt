package com.selfguide.presentation.ui.onboarding

sealed interface OnboardingEffect {
    data object Finished : OnboardingEffect
}

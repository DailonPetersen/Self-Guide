package com.selfguide.presentation.ui.monetization

sealed interface PaywallEffect {
    data class UnlockCity(val cityId: String) : PaywallEffect
    data object UnlockLifetime : PaywallEffect
    data object ManageSubscription : PaywallEffect
}

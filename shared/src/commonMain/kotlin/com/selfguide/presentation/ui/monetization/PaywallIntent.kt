package com.selfguide.presentation.ui.monetization

sealed interface PaywallIntent {
    data class UnlockCity(val cityId: String) : PaywallIntent
    data object UnlockLifetime : PaywallIntent
    data object ManageSubscription : PaywallIntent
}

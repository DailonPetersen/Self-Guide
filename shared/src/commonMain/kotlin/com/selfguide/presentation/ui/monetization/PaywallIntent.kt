package com.selfguide.presentation.ui.monetization

sealed interface PaywallIntent {
    data class ShowSummary(val purchaseSummary: PurchaseSummary) : PaywallIntent
    data object UnlockCity : PaywallIntent
    data object UnlockLifetime : PaywallIntent
}

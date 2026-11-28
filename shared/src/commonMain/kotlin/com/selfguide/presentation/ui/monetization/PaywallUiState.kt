package com.selfguide.presentation.ui.monetization

data class PurchaseSummary(
    val totalPurchases: Int,
    val purchasedCities: List<String>,
    val hasLifetime: Boolean
)

// The paywall has no state of its own: it draws the PurchaseSummary given by the caller.
data object PaywallUiState

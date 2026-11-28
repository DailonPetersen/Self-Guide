package com.selfguide.presentation.ui.monetization

data class PurchaseSummary(
    val totalPurchases: Int,
    val purchasedCities: List<String>,
    val hasLifetime: Boolean
)

data class PaywallUiState(
    val purchaseSummary: PurchaseSummary = PurchaseSummary(
        totalPurchases = 0,
        purchasedCities = emptyList(),
        hasLifetime = false
    ),
    val errorMessage: String? = null
)

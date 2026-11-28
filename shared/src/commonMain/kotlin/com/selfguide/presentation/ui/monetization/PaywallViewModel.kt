package com.selfguide.presentation.ui.monetization

import com.selfguide.domain.repository.BillingService
import com.selfguide.presentation.mvi.MviViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private const val CITY_PRODUCT_ID = "cidade_unica"
private const val LIFETIME_PRODUCT_ID = "passe_vitalicio"

class PaywallViewModel(
    private val billingService: BillingService
) : MviViewModel<PaywallUiState, PaywallIntent, Nothing>(PaywallUiState()) {

    override fun onIntent(intent: PaywallIntent) {
        when (intent) {
            is PaywallIntent.ShowSummary -> updateState { it.copy(purchaseSummary = intent.purchaseSummary) }
            PaywallIntent.UnlockCity -> purchase(CITY_PRODUCT_ID)
            PaywallIntent.UnlockLifetime -> purchase(LIFETIME_PRODUCT_ID)
        }
    }

    // The native checkout must be launched from the main thread.
    private fun purchase(productId: String) {
        scope.launch(Dispatchers.Main) {
            updateState { it.copy(errorMessage = null) }
            // The store only opens the checkout for products it has already queried.
            billingService.getAvailableProducts()
            billingService.startInAppPurchase(productId) { success, error ->
                if (!success) updateState { it.copy(errorMessage = error) }
            }
        }
    }
}

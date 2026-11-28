package com.selfguide.data.remote

import com.selfguide.domain.model.ProductDetails
import com.selfguide.domain.repository.BillingService
import platform.Foundation.NSLog

actual class BillingServiceImpl : BillingService {

    actual override suspend fun startInAppPurchase(
        productId: String,
        onResult: (success: Boolean, error: String?) -> Unit
    ) {
        NSLog("BillingService.startInAppPurchase iOS - productId=$productId")
        onResult(false, "StoreKit not configured in Podfile")
    }

    actual override suspend fun getAvailableProducts(): List<ProductDetails> {
        return emptyList()
    }

    actual override fun finalizePurchase(purchaseToken: String) {
        NSLog("BillingService.finalizePurchase iOS - token=$purchaseToken")
    }

    actual override fun dispose() {
    }
}
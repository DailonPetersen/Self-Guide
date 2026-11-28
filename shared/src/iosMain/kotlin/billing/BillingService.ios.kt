package com.selfguide.billing

import platform.Foundation.NSLog

actual class BillingService {

    actual suspend fun startInAppPurchase(
        productId: String,
        onResult: (success: Boolean, error: String?) -> Unit
    ) {
        NSLog("BillingService.startInAppPurchase iOS - productId=$productId")
        onResult(false, "StoreKit not configured in Podfile")
    }

    actual suspend fun getAvailableProducts(): List<ProductDetails> {
        return emptyList()
    }

    actual fun finalizePurchase(purchaseToken: String) {
        NSLog("BillingService.finalizePurchase iOS - token=$purchaseToken")
    }

    actual fun dispose() {
    }
}
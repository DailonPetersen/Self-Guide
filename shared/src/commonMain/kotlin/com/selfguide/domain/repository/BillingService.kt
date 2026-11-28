package com.selfguide.domain.repository

import com.selfguide.domain.model.ProductDetails

interface BillingService {

    suspend fun startInAppPurchase(
        productId: String,
        onResult: (success: Boolean, error: String?) -> Unit
    )

    suspend fun getAvailableProducts(): List<ProductDetails>

    fun finalizePurchase(purchaseToken: String)

    fun dispose()
}

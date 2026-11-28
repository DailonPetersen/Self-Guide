package com.selfguide.data.remote

import com.selfguide.domain.model.ProductDetails
import com.selfguide.domain.repository.BillingService

expect class BillingServiceImpl : BillingService {
    override suspend fun startInAppPurchase(
        productId: String,
        onResult: (success: Boolean, error: String?) -> Unit
    )

    override suspend fun getAvailableProducts(): List<ProductDetails>

    override fun finalizePurchase(purchaseToken: String)

    override fun dispose()
}

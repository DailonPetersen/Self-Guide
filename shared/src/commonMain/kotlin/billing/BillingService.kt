package com.selfguide.billing

expect class BillingService {
    suspend fun startInAppPurchase(
        productId: String,
        onResult: (success: Boolean, error: String?) -> Unit
    )

    suspend fun getAvailableProducts(): List<ProductDetails>

    fun finalizePurchase(purchaseToken: String)

    fun dispose()
}

data class ProductDetails(
    val productId: String,
    val name: String,
    val description: String,
    val price: String,
    val type: ProductType
)

enum class ProductType {
    IAP_CITY,
    IAP_LIFETIME,
    PIX
}
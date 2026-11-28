package com.selfguide.domain.model

import kotlinx.serialization.Serializable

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

@Serializable
data class UserTier(
    val tier: String,
    val cachedAt: Long,
    val expiresAt: Long
) {
    fun isExpired(): Boolean = System.currentTimeMillis() > expiresAt

    companion object {
        const val TTL_MS = 300_000L // 5 minutos
    }
}

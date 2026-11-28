package com.selfguide.billing

import kotlinx.serialization.Serializable

expect class UserTierCache {
    suspend fun getTier(userId: String, cityId: String?): UserTier?
    
    suspend fun setTier(userId: String, cityId: String?, tier: UserTier)
    
    suspend fun invalidate(userId: String)
    
    suspend fun invalidateAll()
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

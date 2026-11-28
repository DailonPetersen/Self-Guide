package com.selfguide.domain.repository

import com.selfguide.domain.model.UserTier

interface UserTierCache {

    suspend fun getTier(userId: String, cityId: String?): UserTier?

    suspend fun setTier(userId: String, cityId: String?, tier: UserTier)

    suspend fun invalidate(userId: String)

    suspend fun invalidateAll()
}

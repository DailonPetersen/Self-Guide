package com.selfguide.data.local

import com.selfguide.domain.model.UserTier
import com.selfguide.domain.repository.UserTierCache

expect class UserTierCacheImpl() : UserTierCache {
    override suspend fun getTier(userId: String, cityId: String?): UserTier?

    override suspend fun setTier(userId: String, cityId: String?, tier: UserTier)

    override suspend fun invalidate(userId: String)

    override suspend fun invalidateAll()
}

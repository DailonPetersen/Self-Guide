package com.selfguide.data.local

import com.selfguide.domain.model.UserTier
import com.selfguide.domain.repository.UserTierCache
import platform.Foundation.NSUserDefaults

actual class UserTierCacheImpl actual constructor() : UserTierCache {

    actual override suspend fun getTier(userId: String, cityId: String?): UserTier? {
        val key = if (cityId != null) {
            "tier_${userId}_${cityId}"
        } else {
            "tier_${userId}"
        }
        val defaults = NSUserDefaults.standardUserDefaults
        val json = defaults.stringForKey(key) ?: return null
        return try {
            kotlinx.serialization.json.Json.decodeFromString(UserTier.serializer(), json)
        } catch (e: Exception) {
            null
        }
    }

    actual override suspend fun setTier(userId: String, cityId: String?, tier: UserTier) {
        val key = if (cityId != null) {
            "tier_${userId}_${cityId}"
        } else {
            "tier_${userId}"
        }
        val defaults = NSUserDefaults.standardUserDefaults
        val json = kotlinx.serialization.json.Json.encodeToString(UserTier.serializer(), tier)
        defaults.setObject(json, forKey = key)
    }

    actual override suspend fun invalidate(userId: String) {
        val defaults = NSUserDefaults.standardUserDefaults
        defaults.dictionaryRepresentation().keys.filter { it.startsWith("tier_${userId}") }
            .forEach { defaults.removeObjectForKey(it) }
    }

    actual override suspend fun invalidateAll() {
        val defaults = NSUserDefaults.standardUserDefaults
        defaults.dictionaryRepresentation().keys.filter { it.startsWith("tier_") }
            .forEach { defaults.removeObjectForKey(it) }
    }
}

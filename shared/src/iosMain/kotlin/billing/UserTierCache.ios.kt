package com.selfguide.billing

import platform.Foundation.NSUserDefaults

actual class UserTierCache {

    actual suspend fun getTier(userId: String, cityId: String?): UserTier? {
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

    actual suspend fun setTier(userId: String, cityId: String?, tier: UserTier) {
        val key = if (cityId != null) {
            "tier_${userId}_${cityId}"
        } else {
            "tier_${userId}"
        }
        val defaults = NSUserDefaults.standardUserDefaults
        val json = kotlinx.serialization.json.Json.encodeToString(UserTier.serializer(), tier)
        defaults.setObject(json, forKey = key)
    }

    actual suspend fun invalidate(userId: String) {
        val defaults = NSUserDefaults.standardUserDefaults
        defaults.dictionaryRepresentation().keys.filter { it.startsWith("tier_${userId}") }
            .forEach { defaults.removeObjectForKey(it) }
    }

    actual suspend fun invalidateAll() {
        val defaults = NSUserDefaults.standardUserDefaults
        defaults.dictionaryRepresentation().keys.filter { it.startsWith("tier_") }
            .forEach { defaults.removeObjectForKey(it) }
    }
}

package com.selfguide.data.local

import com.selfguide.domain.model.UserTier
import com.selfguide.domain.repository.UserTierCache

actual class UserTierCacheImpl actual constructor() : UserTierCache {

    actual override suspend fun getTier(userId: String, cityId: String?): UserTier? {
        val key = if (cityId != null) {
            "tier_${userId}_${cityId}"
        } else {
            "tier_${userId}"
        }
        val prefs = AndroidPreferences.getPrefs()
        val json = prefs.getString(key, null) ?: return null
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
        val prefs = AndroidPreferences.getPrefs()
        val json = kotlinx.serialization.json.Json.encodeToString(UserTier.serializer(), tier)
        prefs.edit().putString(key, json).apply()
    }

    actual override suspend fun invalidate(userId: String) {
        val prefs = AndroidPreferences.getPrefs()
        val keysToRemove = prefs.all.keys.filter { it.startsWith("tier_${userId}") }
        val editor = prefs.edit()
        keysToRemove.forEach { editor.remove(it) }
        editor.apply()
    }

    actual override suspend fun invalidateAll() {
        val prefs = AndroidPreferences.getPrefs()
        val keysToRemove = prefs.all.keys.filter { it.startsWith("tier_") }
        val editor = prefs.edit()
        keysToRemove.forEach { editor.remove(it) }
        editor.apply()
    }
}

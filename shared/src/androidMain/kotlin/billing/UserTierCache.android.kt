package com.selfguide.billing

import com.selfguide.data.local.AndroidPreferences

actual class UserTierCache {

    actual suspend fun getTier(userId: String, cityId: String?): UserTier? {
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

    actual suspend fun setTier(userId: String, cityId: String?, tier: UserTier) {
        val key = if (cityId != null) {
            "tier_${userId}_${cityId}"
        } else {
            "tier_${userId}"
        }
        val prefs = AndroidPreferences.getPrefs()
        val json = kotlinx.serialization.json.Json.encodeToString(UserTier.serializer(), tier)
        prefs.edit().putString(key, json).apply()
    }

    actual suspend fun invalidate(userId: String) {
        val prefs = AndroidPreferences.getPrefs()
        val keysToRemove = prefs.all.keys.filter { it.startsWith("tier_${userId}") }
        val editor = prefs.edit()
        keysToRemove.forEach { editor.remove(it) }
        editor.apply()
    }

    actual suspend fun invalidateAll() {
        val prefs = AndroidPreferences.getPrefs()
        val keysToRemove = prefs.all.keys.filter { it.startsWith("tier_") }
        val editor = prefs.edit()
        keysToRemove.forEach { editor.remove(it) }
        editor.apply()
    }
}

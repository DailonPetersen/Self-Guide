package com.selfguide.data.local

import com.selfguide.domain.repository.PushTokenStorage

actual class PushTokenStorageImpl actual constructor() : PushTokenStorage {

    actual override fun savePendingToken(token: String, platform: String) {
        val prefs = AndroidPreferences.getPrefs()
        prefs.edit()
            .putString("pending_push_token", token)
            .putString("pending_push_platform", platform)
            .apply()
    }

    actual override fun getPendingToken(): Pair<String, String>? {
        val prefs = AndroidPreferences.getPrefs()
        val token = prefs.getString("pending_push_token", null) ?: return null
        val platform = prefs.getString("pending_push_platform", null) ?: return null
        return Pair(token, platform)
    }

    actual override fun clearPendingToken() {
        val prefs = AndroidPreferences.getPrefs()
        prefs.edit()
            .remove("pending_push_token")
            .remove("pending_push_platform")
            .apply()
    }
}

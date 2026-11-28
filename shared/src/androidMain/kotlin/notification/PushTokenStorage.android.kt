package com.selfguide.notification

import com.selfguide.data.local.AndroidPreferences

actual class PushTokenStorage {

    actual fun savePendingToken(token: String, platform: String) {
        val prefs = AndroidPreferences.getPrefs()
        prefs.edit()
            .putString("pending_push_token", token)
            .putString("pending_push_platform", platform)
            .apply()
    }

    actual fun getPendingToken(): Pair<String, String>? {
        val prefs = AndroidPreferences.getPrefs()
        val token = prefs.getString("pending_push_token", null) ?: return null
        val platform = prefs.getString("pending_push_platform", null) ?: return null
        return Pair(token, platform)
    }

    actual fun clearPendingToken() {
        val prefs = AndroidPreferences.getPrefs()
        prefs.edit()
            .remove("pending_push_token")
            .remove("pending_push_platform")
            .apply()
    }
}

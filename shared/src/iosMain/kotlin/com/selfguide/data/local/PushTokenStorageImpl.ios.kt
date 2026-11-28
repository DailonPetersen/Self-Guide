package com.selfguide.data.local

import com.selfguide.domain.repository.PushTokenStorage
import platform.Foundation.NSUserDefaults

actual class PushTokenStorageImpl actual constructor() : PushTokenStorage {

    actual override fun savePendingToken(token: String, platform: String) {
        val defaults = NSUserDefaults.standardUserDefaults
        defaults.setObject(token, forKey = "pending_push_token")
        defaults.setObject(platform, forKey = "pending_push_platform")
    }

    actual override fun getPendingToken(): Pair<String, String>? {
        val defaults = NSUserDefaults.standardUserDefaults
        val token = defaults.stringForKey("pending_push_token") ?: return null
        val platform = defaults.stringForKey("pending_push_platform") ?: return null
        return Pair(token, platform)
    }

    actual override fun clearPendingToken() {
        val defaults = NSUserDefaults.standardUserDefaults
        defaults.removeObjectForKey("pending_push_token")
        defaults.removeObjectForKey("pending_push_platform")
    }
}

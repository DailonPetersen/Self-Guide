package com.selfguide.data.local

import com.selfguide.domain.repository.PushTokenStorage

expect class PushTokenStorageImpl() : PushTokenStorage {
    override fun savePendingToken(token: String, platform: String)
    override fun getPendingToken(): Pair<String, String>?
    override fun clearPendingToken()
}

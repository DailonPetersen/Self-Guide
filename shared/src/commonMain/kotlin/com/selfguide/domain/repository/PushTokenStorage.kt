package com.selfguide.domain.repository

interface PushTokenStorage {

    fun savePendingToken(token: String, platform: String)

    fun getPendingToken(): Pair<String, String>?

    fun clearPendingToken()
}

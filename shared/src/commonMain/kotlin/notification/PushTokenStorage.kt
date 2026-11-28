package com.selfguide.notification

expect class PushTokenStorage {
    constructor()
    fun savePendingToken(token: String, platform: String)
    fun getPendingToken(): Pair<String, String>?
    fun clearPendingToken()
}

package com.selfguide.data.local

import com.selfguide.domain.model.AuthSession
import com.selfguide.domain.repository.SessionStorage

expect class SessionStorageImpl() : SessionStorage {
    override suspend fun saveSession(session: AuthSession)
    override suspend fun loadSession(): AuthSession?
    override suspend fun clearSession()
}

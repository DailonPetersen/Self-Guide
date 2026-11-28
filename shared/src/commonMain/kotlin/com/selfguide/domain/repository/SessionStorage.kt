package com.selfguide.domain.repository

import com.selfguide.domain.model.AuthSession

interface SessionStorage {

    suspend fun saveSession(session: AuthSession)

    suspend fun loadSession(): AuthSession?

    suspend fun clearSession()
}

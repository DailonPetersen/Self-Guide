package com.selfguide.data.remote

import com.selfguide.domain.model.AuthSession
import com.selfguide.domain.repository.SessionStorage
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionSource
import io.github.jan.supabase.auth.user.UserSession
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.SupabaseClient
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.time.Duration.Companion.seconds

class SupabaseProvider(
    private val config: SupabaseConfig,
    val sessionStorage: SessionStorage
) {
    private var _client: SupabaseClient? = null

    val client: SupabaseClient
        get() = _client ?: createClient()

    private fun createClient(): SupabaseClient {
        return createSupabaseClient(
            supabaseUrl = config.supabaseUrl,
            supabaseKey = config.supabaseAnonKey
        ) {
            install(Auth)
            install(Postgrest)
        }.also { _client = it }
    }

    suspend fun restoreSessionIfNeeded(): Boolean {
        return try {
            if (client.auth.currentSessionOrNull() == null) {
                val savedSession = sessionStorage.loadSession() ?: return false
                val session = UserSession(
                    accessToken = savedSession.accessToken,
                    refreshToken = savedSession.refreshToken,
                    expiresIn = 3600,
                    tokenType = "bearer",
                    user = null,
                    expiresAt = savedSession.expiresAt?.let { Instant.fromEpochSeconds(it) } ?: (Clock.System.now() + 3600.seconds)
                )
                client.auth.importSession(session, source = SessionSource.Storage)
            }
            true
        } catch (e: Exception) {
            sessionStorage.clearSession()
            false
        }
    }
}
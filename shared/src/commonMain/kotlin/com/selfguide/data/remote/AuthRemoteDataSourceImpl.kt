package com.selfguide.data.remote

import com.selfguide.domain.model.AuthSession
import com.selfguide.domain.model.AuthUser
import com.selfguide.network.SupabaseConfig
import com.selfguide.network.SupabaseProvider
import com.selfguide.network.createPushHttpClient
import com.selfguide.notification.PushTokenStorage
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Apple
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.auth.status.SessionSource
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserSession
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.time.Duration.Companion.seconds

class AuthRemoteDataSourceImpl(
    private val provider: SupabaseProvider,
    private val pushTokenStorage: PushTokenStorage,
    private val config: SupabaseConfig
) : AuthRemoteDataSource {

    private val auth get() = provider.client.auth
    private val scope = CoroutineScope(Dispatchers.Default)

    init {
        setupSessionListener()
    }

    private fun setupSessionListener() {
        scope.launch {
            auth.sessionStatus.collectLatest { status ->
                when (status) {
                    is SessionStatus.Authenticated -> {
                        val session = status.session
                        provider.secureStorage.saveSession(
                            AuthSession(
                                accessToken = session.accessToken,
                                refreshToken = session.refreshToken,
                                expiresAt = session.expiresAt.epochSeconds,
                                user = session.user?.let { AuthUser(it.id, it.email) }
                            )
                        )
                        savePendingPushToken(session.accessToken)
                    }
                    is SessionStatus.NotAuthenticated -> {
                        if (status.isSignOut) {
                            provider.secureStorage.clearSession()
                        }
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun savePendingPushToken(accessToken: String) {
        val pending = pushTokenStorage.getPendingToken() ?: return
        val session = auth.currentSessionOrNull() ?: return
        val userId = session.user?.id ?: return

        scope.launch {
            try {
                val client = createPushHttpClient()
                client.post("${config.supabaseUrl}/rest/v1/push_tokens") {
                    headers {
                        append(HttpHeaders.ContentType, "application/json")
                        append(HttpHeaders.Authorization, "Bearer $accessToken")
                        append("apikey", config.supabaseAnonKey)
                        append("Prefer", "resolution=merge-duplicates")
                    }
                    setBody(
                        buildMap {
                            put("usuario_id", userId)
                            if (pending.second == "android") {
                                put("fcm_token", pending.first)
                            } else {
                                put("apns_token", pending.first)
                            }
                            put("device_platform", pending.second)
                        }
                    )
                }
                pushTokenStorage.clearPendingToken()
            } catch (e: Exception) {
                println("Error saving push token: ${e.message}")
            }
        }
    }

    override suspend fun signUp(email: String, password: String): AuthUser {
        val user = auth.signUpWith(Email) {
            this.email = email
            this.password = password
        } ?: throw Exception("Sign up failed")
        return AuthUser(id = user.id, email = user.email)
    }

    override suspend fun signIn(email: String, password: String) {
        auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    override suspend fun signInWithGoogle(idToken: String): AuthUser {
        auth.signInWith(IDToken) {
            this.idToken = idToken
            this.provider = Google
        }
        val user = auth.currentSessionOrNull()?.user ?: throw Exception("Sign in failed")
        return AuthUser(id = user.id, email = user.email)
    }

    override suspend fun signInWithApple(idToken: String): AuthUser {
        auth.signInWith(IDToken) {
            this.idToken = idToken
            this.provider = Apple
        }
        val user = auth.currentSessionOrNull()?.user ?: throw Exception("Sign in failed")
        return AuthUser(id = user.id, email = user.email)
    }

    override suspend fun signOut() {
        auth.signOut()
    }

    override suspend fun getCurrentUser(): AuthUser? {
        val user = auth.currentSessionOrNull()?.user ?: return null
        return AuthUser(id = user.id, email = user.email)
    }

    override suspend fun restoreSession(): Boolean = provider.restoreSessionIfNeeded()
}
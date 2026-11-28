package com.selfguide.data.remote

import com.selfguide.domain.model.AuthUser

interface AuthRemoteDataSource {
    suspend fun signUp(email: String, password: String): AuthUser
    suspend fun signIn(email: String, password: String)
    suspend fun signInWithGoogle(idToken: String): AuthUser
    suspend fun signInWithApple(idToken: String): AuthUser
    suspend fun signOut()
    suspend fun getCurrentUser(): AuthUser?
    suspend fun restoreSession(): Boolean
}
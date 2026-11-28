package com.selfguide.domain.repository

import com.selfguide.domain.model.AuthUser

interface AuthRepository {

    suspend fun signUp(email: String, password: String): Result<AuthUser>

    suspend fun signIn(email: String, password: String): Result<Unit>

    suspend fun signInWithGoogle(idToken: String): Result<AuthUser>

    suspend fun signInWithApple(idToken: String): Result<AuthUser>

    suspend fun signOut(): Result<Unit>

    suspend fun getCurrentUser(): AuthUser?

    suspend fun restoreSession(): Boolean
}
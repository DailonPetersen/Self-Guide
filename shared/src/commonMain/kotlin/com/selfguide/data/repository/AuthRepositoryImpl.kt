package com.selfguide.data.repository

import com.selfguide.data.remote.AuthRemoteDataSource
import com.selfguide.domain.model.AuthUser
import com.selfguide.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val remoteDataSource: AuthRemoteDataSource
) : AuthRepository {

    override suspend fun signUp(email: String, password: String): Result<AuthUser> = runCatching {
        remoteDataSource.signUp(email, password)
    }

    override suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
        remoteDataSource.signIn(email, password)
    }

    override suspend fun signInWithGoogle(idToken: String): Result<AuthUser> = runCatching {
        remoteDataSource.signInWithGoogle(idToken)
    }

    override suspend fun signInWithApple(idToken: String): Result<AuthUser> = runCatching {
        remoteDataSource.signInWithApple(idToken)
    }

    override suspend fun signOut(): Result<Unit> = runCatching {
        remoteDataSource.signOut()
    }

    override suspend fun getCurrentUser(): AuthUser? = remoteDataSource.getCurrentUser()

    override suspend fun restoreSession(): Boolean = remoteDataSource.restoreSession()
}
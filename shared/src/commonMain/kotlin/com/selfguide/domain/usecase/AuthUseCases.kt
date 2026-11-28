package com.selfguide.domain.usecase

import com.selfguide.domain.model.AuthUser
import com.selfguide.domain.repository.AuthRepository

class SignInUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<Unit> =
        repository.signIn(email, password)
}

class SignUpUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<AuthUser> =
        repository.signUp(email, password)
}

class SignInWithGoogleUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(idToken: String): Result<AuthUser> =
        repository.signInWithGoogle(idToken)
}

class SignInWithAppleUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(idToken: String): Result<AuthUser> =
        repository.signInWithApple(idToken)
}

class SignOutUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(): Result<Unit> = repository.signOut()
}

class GetCurrentUserUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(): AuthUser? = repository.getCurrentUser()
}

class RestoreSessionUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(): Boolean = repository.restoreSession()
}
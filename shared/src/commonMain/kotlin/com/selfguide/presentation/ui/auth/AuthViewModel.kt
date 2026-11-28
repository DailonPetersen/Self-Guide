package com.selfguide.presentation.ui.auth

import com.selfguide.domain.usecase.GetCurrentUserUseCase
import com.selfguide.domain.usecase.RestoreSessionUseCase
import com.selfguide.domain.usecase.SignInUseCase
import com.selfguide.domain.usecase.SignOutUseCase
import com.selfguide.domain.usecase.SignUpUseCase
import com.selfguide.presentation.mvi.MviViewModel
import kotlinx.coroutines.launch

class AuthViewModel(
    private val signInUseCase: SignInUseCase,
    private val signUpUseCase: SignUpUseCase,
    private val signOutUseCase: SignOutUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val restoreSessionUseCase: RestoreSessionUseCase
) : MviViewModel<AuthUiState, AuthIntent, Nothing>(AuthUiState()) {

    override fun onIntent(intent: AuthIntent) {
        when (intent) {
            AuthIntent.RestoreSession -> restoreSession()
            is AuthIntent.SignIn -> signIn(intent.email, intent.password)
            is AuthIntent.SignUp -> signUp(intent.email, intent.password)
            AuthIntent.SignOut -> signOut()
        }
    }

    private fun restoreSession() {
        scope.launch {
            updateState { AuthUiState(isLoading = true) }
            val restored = restoreSessionUseCase()
            val user = getCurrentUserUseCase()
            updateState {
                if (restored || user != null) {
                    AuthUiState(isAuthenticated = true, user = user)
                } else {
                    AuthUiState(isAuthenticated = false)
                }
            }
        }
    }

    private fun signIn(email: String, password: String) {
        scope.launch {
            updateState { AuthUiState(isLoading = true) }
            signInUseCase(email, password).fold(
                onSuccess = {
                    val user = getCurrentUserUseCase()
                    updateState { AuthUiState(isAuthenticated = true, user = user) }
                },
                onFailure = { error ->
                    updateState { AuthUiState(errorMessage = error.message ?: "Sign in failed") }
                }
            )
        }
    }

    private fun signUp(email: String, password: String) {
        scope.launch {
            updateState { AuthUiState(isLoading = true) }
            signUpUseCase(email, password).fold(
                onSuccess = { user ->
                    updateState { AuthUiState(isAuthenticated = true, user = user) }
                },
                onFailure = { error ->
                    updateState { AuthUiState(errorMessage = error.message ?: "Sign up failed") }
                }
            )
        }
    }

    private fun signOut() {
        scope.launch {
            signOutUseCase()
            updateState { AuthUiState(isAuthenticated = false) }
        }
    }
}

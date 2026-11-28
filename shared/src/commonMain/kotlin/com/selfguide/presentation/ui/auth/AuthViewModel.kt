package com.selfguide.presentation.ui.auth

import com.selfguide.domain.usecase.GetCurrentUserUseCase
import com.selfguide.domain.usecase.RestoreSessionUseCase
import com.selfguide.domain.usecase.SignInUseCase
import com.selfguide.domain.usecase.SignOutUseCase
import com.selfguide.domain.usecase.SignUpUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val signInUseCase: SignInUseCase,
    private val signUpUseCase: SignUpUseCase,
    private val signOutUseCase: SignOutUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val restoreSessionUseCase: RestoreSessionUseCase
) {
    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun restoreSession() {
        scope.launch {
            _uiState.value = AuthUiState.Loading
            val restored = restoreSessionUseCase()
            val user = getCurrentUserUseCase()
            _uiState.value = if (restored || user != null) {
                AuthUiState.Authenticated(user)
            } else {
                AuthUiState.Unauthenticated
            }
        }
    }

    fun signIn(email: String, password: String) {
        scope.launch {
            _uiState.value = AuthUiState.Loading
            signInUseCase(email, password).fold(
                onSuccess = { _uiState.value = AuthUiState.Authenticated(getCurrentUserUseCase()) },
                onFailure = { _uiState.value = AuthUiState.Error(it.message ?: "Sign in failed") }
            )
        }
    }

    fun signUp(email: String, password: String) {
        scope.launch {
            _uiState.value = AuthUiState.Loading
            signUpUseCase(email, password).fold(
                onSuccess = { _uiState.value = AuthUiState.Authenticated(it) },
                onFailure = { _uiState.value = AuthUiState.Error(it.message ?: "Sign up failed") }
            )
        }
    }

    fun signOut() {
        scope.launch {
            signOutUseCase()
            _uiState.value = AuthUiState.Unauthenticated
        }
    }

    fun clear() {
        scope.cancel()
    }
}
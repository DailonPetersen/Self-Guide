package com.selfguide.presentation.ui.auth

sealed interface AuthIntent {
    data object RestoreSession : AuthIntent
    data class SignIn(val email: String, val password: String) : AuthIntent
    data class SignUp(val email: String, val password: String) : AuthIntent
    data object SignOut : AuthIntent
}

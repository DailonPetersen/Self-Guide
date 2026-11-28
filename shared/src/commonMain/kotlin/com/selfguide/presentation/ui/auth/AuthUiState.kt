package com.selfguide.presentation.ui.auth

import com.selfguide.domain.model.AuthUser

data class AuthUiState(
    val isLoading: Boolean = false,
    /** `null` while the authentication status is unknown. */
    val isAuthenticated: Boolean? = null,
    val user: AuthUser? = null,
    val errorMessage: String? = null
)

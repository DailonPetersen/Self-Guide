package com.selfguide.presentation.ui.profile

import com.selfguide.domain.model.UserReputation

sealed class ProfileUiState {
    data object Idle : ProfileUiState()
    data object Loading : ProfileUiState()
    data class Success(val reputation: UserReputation?) : ProfileUiState()
    data class Error(val message: String) : ProfileUiState()
}
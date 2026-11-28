package com.selfguide.presentation.ui.profile

import com.selfguide.domain.usecase.GetCurrentUserUseCase
import com.selfguide.domain.usecase.GetReputationUseCase
import com.selfguide.presentation.mvi.MviViewModel
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val getReputationUseCase: GetReputationUseCase
) : MviViewModel<ProfileUiState, ProfileIntent, Nothing>(ProfileUiState()) {

    override fun onIntent(intent: ProfileIntent) {
        when (intent) {
            ProfileIntent.LoadProfile -> loadProfile()
        }
    }

    private fun loadProfile() {
        scope.launch {
            updateState { ProfileUiState(isLoading = true) }
            val user = getCurrentUserUseCase()
            if (user == null) {
                updateState { ProfileUiState(isLoading = false) }
                return@launch
            }
            val result = getReputationUseCase(user.id)
            val profile = UserProfile(
                name = user.email ?: "User",
                email = user.email ?: "",
                visitedPoints = 0,
                unlockedCities = 0,
                reputation = result.getOrNull()
            )
            val errorMessage = result.exceptionOrNull()?.let { it.message ?: "Unknown error" }
            updateState { ProfileUiState(isLoading = false, profile = profile, errorMessage = errorMessage) }
        }
    }
}

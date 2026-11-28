package com.selfguide.presentation.ui.profile

import com.selfguide.domain.model.UserReputation

data class UserProfile(
    val name: String,
    val email: String,
    val visitedPoints: Int,
    val unlockedCities: Int,
    val reputation: UserReputation?
)

data class ProfileUiState(
    val isLoading: Boolean = true,
    /** `null` after loading means there is no signed-in user. */
    val profile: UserProfile? = null,
    /** Set when the reputation request fails; the profile is still shown without it. */
    val errorMessage: String? = null
)

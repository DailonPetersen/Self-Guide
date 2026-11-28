package com.selfguide.presentation.ui.profile

sealed interface ProfileIntent {
    data object LoadProfile : ProfileIntent
}

package com.selfguide.presentation.ui.home

sealed interface HomeEffect {
    data class Show(val destination: HomeDestination) : HomeEffect
}

enum class HomeDestination {
    ONBOARDING,
    POINT_LIST,
    CITY_SEARCH,
    DEGRADED_MODE
}

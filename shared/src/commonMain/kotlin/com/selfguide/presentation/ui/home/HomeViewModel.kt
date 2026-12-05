package com.selfguide.presentation.ui.home

import com.selfguide.domain.model.LocationMode
import com.selfguide.domain.repository.AppSettingsStore
import com.selfguide.domain.usecase.StartGeofencingUseCase
import com.selfguide.platform.debugUserId
import com.selfguide.presentation.mvi.MviViewModel
import kotlinx.coroutines.launch

class HomeViewModel(
    private val settingsStore: AppSettingsStore,
    private val startGeofencing: StartGeofencingUseCase
) : MviViewModel<HomeUiState, HomeIntent, HomeEffect>(HomeUiState) {

    override fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.Refresh -> refresh()
        }
    }

    private fun refresh() {
        scope.launch {
            val destination = when {
                !settingsStore.isOnboardingCompleted() -> HomeDestination.ONBOARDING
                settingsStore.getLocationMode() == LocationMode.CITY -> HomeDestination.CITY_SEARCH
                !startGeofencing.hasLocationPermission() -> HomeDestination.DEGRADED_MODE
                else -> HomeDestination.POINT_LIST
            }
            emitEffect(HomeEffect.Show(destination))
            if (destination == HomeDestination.POINT_LIST) startGeofences()
        }
    }

    private suspend fun startGeofences() {
        // There is no login yet: only the debug build has a user.
        val userId = debugUserId ?: return
        val result = startGeofencing(userId)
        println("Geofencing start: success=${result.success} points=${result.registeredPoints} error=${result.error}")
    }
}

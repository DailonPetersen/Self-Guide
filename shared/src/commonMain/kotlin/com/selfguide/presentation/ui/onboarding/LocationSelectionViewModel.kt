package com.selfguide.presentation.ui.onboarding

import com.selfguide.domain.model.LocationMode
import com.selfguide.domain.repository.AppSettingsStore
import com.selfguide.domain.repository.LocationProvider
import com.selfguide.presentation.mvi.MviViewModel
import kotlinx.coroutines.launch

class LocationSelectionViewModel(
    private val settingsStore: AppSettingsStore,
    private val locationProvider: LocationProvider
) : MviViewModel<LocationSelectionUiState, LocationSelectionIntent, LocationSelectionEffect>(
    LocationSelectionUiState()
) {

    override fun onIntent(intent: LocationSelectionIntent) {
        when (intent) {
            LocationSelectionIntent.RequestCurrentLocation -> showDialog(LocationDialog.LOCATION)
            LocationSelectionIntent.DismissPermissionDialog -> showDialog(null)
            LocationSelectionIntent.ConfirmPermission -> {
                showDialog(null)
                chooseMode(LocationMode.GPS, LocationSelectionEffect.RequestLocationPermission)
            }
            is LocationSelectionIntent.LocationPermissionResult ->
                if (intent.granted) {
                    askBackgroundLocation()
                } else {
                    // Without location there is nothing else to ask: the app opens in degraded mode.
                    emitEffect(LocationSelectionEffect.UseCurrentLocation)
                }
            LocationSelectionIntent.ConfirmBackgroundPermission -> {
                showDialog(null)
                emitEffect(LocationSelectionEffect.RequestBackgroundPermission)
            }
            LocationSelectionIntent.SkipBackgroundPermission -> {
                showDialog(null)
                emitEffect(LocationSelectionEffect.RequestNotificationPermission)
            }
            LocationSelectionIntent.BackgroundPermissionResult ->
                emitEffect(LocationSelectionEffect.RequestNotificationPermission)
            LocationSelectionIntent.NotificationPermissionResult ->
                emitEffect(LocationSelectionEffect.UseCurrentLocation)
            LocationSelectionIntent.SelectCity -> chooseMode(LocationMode.CITY, LocationSelectionEffect.SelectCity)
        }
    }

    // Nothing to explain when it is already granted, which includes Android below 10.
    private fun askBackgroundLocation() {
        if (locationProvider.hasBackgroundLocationPermission()) {
            emitEffect(LocationSelectionEffect.RequestNotificationPermission)
        } else {
            showDialog(LocationDialog.BACKGROUND_LOCATION)
        }
    }

    private fun showDialog(dialog: LocationDialog?) {
        updateState { it.copy(dialog = dialog) }
    }

    private fun chooseMode(mode: LocationMode, next: LocationSelectionEffect) {
        scope.launch {
            settingsStore.setLocationMode(mode)
            emitEffect(next)
        }
    }
}

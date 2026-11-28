package com.selfguide.presentation.ui.onboarding

import com.selfguide.presentation.mvi.MviViewModel

class LocationSelectionViewModel :
    MviViewModel<LocationSelectionUiState, LocationSelectionIntent, LocationSelectionEffect>(
        LocationSelectionUiState()
    ) {

    override fun onIntent(intent: LocationSelectionIntent) {
        when (intent) {
            LocationSelectionIntent.RequestCurrentLocation ->
                updateState { it.copy(showPermissionDialog = true) }
            LocationSelectionIntent.DismissPermissionDialog ->
                updateState { it.copy(showPermissionDialog = false) }
            LocationSelectionIntent.ConfirmPermission -> {
                updateState { it.copy(showPermissionDialog = false) }
                emitEffect(LocationSelectionEffect.UseCurrentLocation)
            }
            LocationSelectionIntent.SelectCity -> emitEffect(LocationSelectionEffect.SelectCity)
        }
    }
}

package com.selfguide.presentation.ui.permissions

import com.selfguide.domain.model.LocationMode
import com.selfguide.domain.repository.AppSettingsStore
import com.selfguide.domain.repository.LocationProvider
import com.selfguide.presentation.mvi.MviViewModel
import kotlinx.coroutines.launch

/** Banner for the permissions the automatic notifications need. Nothing is asked without a tap. */
class AutoAlertsViewModel(
    private val settingsStore: AppSettingsStore,
    private val locationProvider: LocationProvider
) : MviViewModel<AutoAlertsUiState, AutoAlertsIntent, AutoAlertsEffect>(AutoAlertsUiState()) {

    private var notificationsGranted = true

    override fun onIntent(intent: AutoAlertsIntent) {
        when (intent) {
            is AutoAlertsIntent.Refresh -> {
                notificationsGranted = intent.notificationsGranted
                refreshBanner()
            }
            AutoAlertsIntent.Enable ->
                if (locationProvider.hasBackgroundLocationPermission()) {
                    requestMissingNotifications()
                } else {
                    showExplanation(true)
                }
            AutoAlertsIntent.ConfirmBackgroundExplanation -> {
                showExplanation(false)
                emitEffect(AutoAlertsEffect.RequestBackgroundLocation)
            }
            AutoAlertsIntent.SkipBackgroundLocation -> {
                showExplanation(false)
                requestMissingNotifications()
            }
            AutoAlertsIntent.DismissBackgroundExplanation -> showExplanation(false)
            is AutoAlertsIntent.BackgroundLocationResult -> {
                refreshBanner()
                // The settings screen also gives access to the notifications, so it ends the flow.
                if (intent.result == PermissionResult.BLOCKED) {
                    emitEffect(AutoAlertsEffect.OpenSettings)
                } else {
                    requestMissingNotifications()
                }
            }
            is AutoAlertsIntent.NotificationsResult -> {
                notificationsGranted = intent.result == PermissionResult.GRANTED
                refreshBanner()
                if (intent.result == PermissionResult.BLOCKED) emitEffect(AutoAlertsEffect.OpenSettings)
            }
        }
    }

    private fun requestMissingNotifications() {
        if (!notificationsGranted) emitEffect(AutoAlertsEffect.RequestNotifications)
    }

    private fun showExplanation(show: Boolean) {
        updateState { it.copy(showBackgroundExplanation = show) }
    }

    private fun refreshBanner() {
        scope.launch {
            // Users who chose a city have no geofences, so nothing to enable.
            val show = settingsStore.getLocationMode() == LocationMode.GPS &&
                (!locationProvider.hasBackgroundLocationPermission() || !notificationsGranted)
            updateState { it.copy(showBanner = show) }
        }
    }
}

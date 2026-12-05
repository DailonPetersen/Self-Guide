package com.selfguide.presentation.ui.onboarding

import com.selfguide.domain.repository.AppSettingsStore
import com.selfguide.presentation.mvi.MviViewModel
import kotlinx.coroutines.launch

class DownloadPreferencesViewModel(
    private val settingsStore: AppSettingsStore
) : MviViewModel<DownloadPreferencesUiState, DownloadPreferencesIntent, DownloadPreferencesEffect>(
    DownloadPreferencesUiState()
) {

    // A choice made while the stored preferences are still loading must not be overwritten by them.
    private var modeChosen = false
    private var versionChosen = false

    private val loadJob = scope.launch {
        val mode = settingsStore.getDownloadMode()
        val version = settingsStore.getAudioVersion()
        updateState {
            it.copy(
                selectedMode = if (modeChosen) it.selectedMode else mode,
                selectedVersion = if (versionChosen) it.selectedVersion else version
            )
        }
    }

    override fun onIntent(intent: DownloadPreferencesIntent) {
        when (intent) {
            is DownloadPreferencesIntent.SelectMode -> {
                modeChosen = true
                updateState { it.copy(selectedMode = intent.mode) }
            }
            is DownloadPreferencesIntent.SelectVersion -> {
                versionChosen = true
                updateState { it.copy(selectedVersion = intent.version) }
            }
            DownloadPreferencesIntent.Confirm -> confirm()
        }
    }

    private fun confirm() {
        scope.launch {
            loadJob.join()
            val selection = uiState.value
            settingsStore.setDownloadMode(selection.selectedMode)
            settingsStore.setAudioVersion(selection.selectedVersion)
            settingsStore.setOnboardingCompleted()
            emitEffect(DownloadPreferencesEffect.Confirmed(selection.selectedMode, selection.selectedVersion))
        }
    }
}

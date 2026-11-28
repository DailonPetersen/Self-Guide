package com.selfguide.presentation.ui.settings

import com.selfguide.domain.repository.AudioCacheManager
import com.selfguide.domain.repository.AudioDownloader
import com.selfguide.presentation.mvi.MviViewModel
import kotlinx.coroutines.launch

class SettingsCacheViewModel(
    private val cacheManager: AudioCacheManager,
    private val downloader: AudioDownloader
) : MviViewModel<SettingsCacheUiState, SettingsCacheIntent, Nothing>(SettingsCacheUiState()) {

    init {
        scope.launch {
            downloader.downloadProgress.collect { progress ->
                updateState { it.copy(downloadProgress = progress) }
            }
        }
        scope.launch {
            cacheManager.cacheSizeMb.collect { sizeMb ->
                updateState { it.copy(cacheSizeMb = sizeMb) }
            }
        }
    }

    override fun onIntent(intent: SettingsCacheIntent) {
        when (intent) {
            SettingsCacheIntent.ClearCache -> clearCache()
        }
    }

    private fun clearCache() {
        scope.launch { cacheManager.clearCache() }
    }
}

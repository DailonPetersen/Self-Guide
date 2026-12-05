package com.selfguide.domain.usecase

import com.selfguide.domain.model.DownloadMode
import com.selfguide.domain.repository.AppSettingsStore
import com.selfguide.domain.repository.AudioDownloader
import com.selfguide.domain.repository.TouristSpotRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch

/** Keeps the audio files in step with the active points of the local cache. */
class OfflineAudiosUseCase(
    private val repository: TouristSpotRepository,
    private val downloader: AudioDownloader,
    private val settingsStore: AppSettingsStore
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var downloadJob: Job? = null

    /**
     * In Offline Mode, downloads in background the default version of the active points. A new
     * call replaces the one running; files already on the device are not downloaded again.
     */
    fun downloadActivePoints() {
        val previous = downloadJob
        downloadJob = scope.launch {
            previous?.cancelAndJoin()
            if (settingsStore.getDownloadMode() != DownloadMode.OFFLINE) return@launch
            val points = repository.getCachedPoints().getOrNull() ?: return@launch
            val version = settingsStore.getAudioVersion()
            downloader.startDownloadForPoints(points, offlineMode = true, defaultVersion = version)
                .forEach { repository.setAudioCached(it, version, true) }
        }
    }

    /** Deletes the files of the points that left the active list, consumed ones included. */
    suspend fun deleteOutsideActiveList() {
        // An unreadable cache must not be taken as an empty list.
        val activeIds = repository.getCachedPoints().getOrNull()?.map { it.id } ?: return
        downloader.deleteAudiosExcept(activeIds)
        repository.clearAudioCachedExcept(activeIds)
    }
}

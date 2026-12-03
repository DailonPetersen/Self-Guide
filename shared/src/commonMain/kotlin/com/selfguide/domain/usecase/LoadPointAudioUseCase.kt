package com.selfguide.domain.usecase

import com.selfguide.domain.model.AudioDownloadError
import com.selfguide.domain.model.AudioDownloadException
import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.TouristSpot
import com.selfguide.domain.model.audioUrl
import com.selfguide.domain.repository.AudioDownloader
import com.selfguide.domain.repository.TouristSpotRepository

/** Gives the local file of a point audio, downloading it on demand, and marks it in the cache. */
class LoadPointAudioUseCase(
    private val repository: TouristSpotRepository,
    private val downloader: AudioDownloader
) {
    suspend operator fun invoke(
        point: TouristSpot,
        version: AudioVersion,
        onProgress: (Int) -> Unit = {}
    ): Result<String> {
        val current = latest(point)
        val url = current.audioUrl(version)
            ?: return Result.failure(AudioDownloadException(AudioDownloadError.NOT_FOUND))
        return downloader.download(point.id, version, url, current.contentHash, onProgress)
            .onSuccess { repository.setAudioCached(point.id, version, true) }
    }

    /** Drops a file that does not play, so the next load downloads it again. */
    suspend fun discard(point: TouristSpot, version: AudioVersion) {
        val current = latest(point)
        val url = current.audioUrl(version) ?: return
        downloader.deleteAudio(point.id, version, url, current.contentHash)
        repository.setAudioCached(point.id, version, false)
    }

    // The caller may hold an outdated point, and downloading an old revision deletes the newer one.
    private suspend fun latest(point: TouristSpot): TouristSpot =
        repository.findPointById(point.id).getOrNull() ?: point
}

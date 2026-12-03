package com.selfguide.domain.repository

import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.DownloadProgress
import com.selfguide.domain.model.TouristSpot
import kotlinx.coroutines.flow.StateFlow

interface AudioDownloader {

    val downloadProgress: StateFlow<DownloadProgress>

    /**
     * Returns the local path of the audio, downloading it only if it is not on the device yet.
     * A new download deletes the older revisions of the same point and version.
     * Fails with [com.selfguide.domain.model.AudioDownloadException]. [onProgress] receives a
     * percentage when the size is known.
     */
    suspend fun download(
        pointId: String,
        version: AudioVersion,
        url: String,
        contentHash: String?,
        onProgress: (Int) -> Unit = {}
    ): Result<String>

    /** Downloads [defaultVersion] of the active points; returns the ids now available offline. */
    suspend fun startDownloadForPoints(
        points: List<TouristSpot>,
        offlineMode: Boolean,
        defaultVersion: AudioVersion
    ): List<String>

    /** Deletes one downloaded version, e.g. a file that does not play. */
    suspend fun deleteAudio(pointId: String, version: AudioVersion, url: String, contentHash: String?)

    /** Deletes every downloaded file of points that are not in [pointIds]. */
    suspend fun deleteAudiosExcept(pointIds: List<String>)
}

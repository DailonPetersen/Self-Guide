package com.selfguide.domain.repository

import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.DownloadProgress
import com.selfguide.domain.model.TouristSpot
import kotlinx.coroutines.flow.StateFlow

interface AudioDownloader {

    val downloadProgress: StateFlow<DownloadProgress>

    suspend fun startDownloadForPoints(
        points: List<TouristSpot>,
        offlineMode: Boolean,
        defaultVersion: AudioVersion
    )

    suspend fun deleteRemovedAudios(
        previousPoints: List<String>,
        newPoints: List<String>
    )
}

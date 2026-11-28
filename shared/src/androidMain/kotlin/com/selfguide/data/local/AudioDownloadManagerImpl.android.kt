package com.selfguide.data.local

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.DownloadProgress
import com.selfguide.domain.model.DownloadStatus
import com.selfguide.domain.model.TouristSpot
import com.selfguide.domain.repository.AudioCacheManager
import com.selfguide.domain.repository.AudioDownloader
import java.io.File
import kotlin.coroutines.resume
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine

actual class AudioDownloadManagerImpl(private val context: Context) : AudioDownloader, AudioCacheManager {
    actual constructor() : this(AndroidPreferences.getContext()!!)
    private val _downloadProgress = MutableStateFlow(DownloadProgress(0, 0, DownloadStatus.Idle))
    actual override val downloadProgress: StateFlow<DownloadProgress> = _downloadProgress.asStateFlow()

    private val _cacheSizeMb = MutableStateFlow(0.0)
    actual override val cacheSizeMb: Flow<Double> = _cacheSizeMb

    @RequiresApi(Build.VERSION_CODES.HONEYCOMB)
    actual override suspend fun startDownloadForPoints(
        points: List<TouristSpot>,
        offlineMode: Boolean,
        defaultVersion: AudioVersion
    ) {
        if (!offlineMode) {
            _downloadProgress.update { DownloadProgress(0, 0, DownloadStatus.Idle) }
            return
        }

        val activePoints = points.filter { it.isActive }
        if (activePoints.isEmpty()) return

        _downloadProgress.update { DownloadProgress(0, activePoints.size, DownloadStatus.Downloading) }

        val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val audioDir = File(context.getExternalFilesDir(null), "audio").apply { mkdirs() }

        for (point in activePoints) {
            val audioUrl = when (defaultVersion) {
                AudioVersion.FAST -> point.quickAudioUrl
                AudioVersion.FULL -> point.fullAudioUrl
            } ?: continue

            val fileName = "${point.id}.mp3"
            val destFile = File(audioDir, fileName)

            if (destFile.exists()) {
                _downloadProgress.update { current ->
                    current.copy(completed = current.completed + 1)
                }
                continue
            }

            val request = DownloadManager.Request(Uri.parse(audioUrl))
                .setTitle("Downloading audio: ${point.name}")
                .setDescription("Pre-download for Offline Mode")
                .setDestinationUri(Uri.fromFile(destFile))
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
                .setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI or DownloadManager.Request.NETWORK_MOBILE)

            val downloadId = downloadManager.enqueue(request)

            val success = suspendCancellableCoroutine<Boolean> { cont ->
                CoroutineScope(Dispatchers.IO).launch {
                    var completed = false
                    while (!completed && cont.isActive) {
                        val cursor = downloadManager.query(
                            DownloadManager.Query().setFilterById(downloadId)
                        )
                        if (cursor.moveToFirst()) {
                            val status = cursor.getInt(
                                cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)
                            )
                            when (status) {
                                DownloadManager.STATUS_SUCCESSFUL -> {
                                    completed = true
                                    cont.resume(true)
                                }
                                DownloadManager.STATUS_FAILED -> {
                                    cont.resume(false)
                                    return@launch
                                }
                            }
                        }
                        cursor.close()
                        kotlinx.coroutines.delay(200)
                    }
                    if (!cont.isActive) {
                        downloadManager.remove(downloadId)
                    }
                }
            }

            if (success) {
                _downloadProgress.update { current ->
                    current.copy(completed = current.completed + 1)
                }
            } else {
                _downloadProgress.update { current ->
                    current.copy(
                        status = DownloadStatus.Error,
                        lastError = "Failed to download audio for ${point.name}"
                    )
                }
                return
            }
        }

        _downloadProgress.update { current ->
            current.copy(status = DownloadStatus.Completed)
        }
        updateCacheSize()
    }

    @RequiresApi(Build.VERSION_CODES.FROYO)
    actual override suspend fun clearCache() {
        _downloadProgress.update { DownloadProgress(0, 0, DownloadStatus.Cleaning) }

        val audioDir = File(context.getExternalFilesDir(null), "audio")
        if (audioDir.exists()) {
            audioDir.listFiles()?.forEach { it.delete() }
        }

        _downloadProgress.update { DownloadProgress(0, 0, DownloadStatus.Idle) }
        _cacheSizeMb.update { 0.0 }
    }

    @RequiresApi(Build.VERSION_CODES.FROYO)
    actual override suspend fun deleteRemovedAudios(
        previousPoints: List<String>,
        newPoints: List<String>
    ) {
        val removedPoints = previousPoints.filterNot { newPoints.contains(it) }

        val audioDir = File(context.getExternalFilesDir(null), "audio")
        removedPoints.forEach { pointId ->
            File(audioDir, "$pointId.mp3").delete()
        }

        updateCacheSize()
    }

    @RequiresApi(Build.VERSION_CODES.FROYO)
    private fun updateCacheSize() {
        CoroutineScope(Dispatchers.IO).launch {
            val audioDir = File(context.getExternalFilesDir(null), "audio")
            if (audioDir.exists()) {
                var totalBytes = 0L
                audioDir.walkTopDown().forEach { file ->
                    if (file.isFile) totalBytes += file.length()
                }
                _cacheSizeMb.update { (totalBytes / (1024.0 * 1024.0)) }
            }
        }
    }
}

package com.selfguide.data.local

import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.DownloadProgress
import com.selfguide.domain.model.DownloadStatus
import com.selfguide.domain.model.TouristSpot
import com.selfguide.domain.repository.AudioCacheManager
import com.selfguide.domain.repository.AudioDownloader
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSNumber
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSURL
import platform.Foundation.NSURLSession
import platform.Foundation.NSURLSessionConfiguration
import platform.Foundation.NSUserDomainMask

actual class AudioDownloadManagerImpl actual constructor() : AudioDownloader, AudioCacheManager {
    private val _downloadProgress = MutableStateFlow(DownloadProgress(0, 0, DownloadStatus.Idle))
    actual override val downloadProgress: StateFlow<DownloadProgress> = _downloadProgress.asStateFlow()

    private val _cacheSizeMb = MutableStateFlow(0.0)
    actual override val cacheSizeMb: Flow<Double> = _cacheSizeMb

    private val fileManager = NSFileManager.defaultManager

    private fun getAudioDirectory(): NSURL {
        val directories = NSSearchPathForDirectoriesInDomains(
            directory = NSDocumentDirectory,
            domainMask = NSUserDomainMask,
            expandTilde = true
        )
        val documentsDir = directories.first() as NSString
        val audioDir = documentsDir.stringByAppendingPathComponent("audio")
        val audioDirURL = NSURL.fileURLWithPath(audioDir)

        if (!fileManager.fileExistsAtPath(audioDir)) {
            fileManager.createDirectoryAtURL(
                url = audioDirURL,
                withIntermediateDirectories = true,
                attributes = null,
                error = null
            )
        }

        return audioDirURL
    }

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

        val session = NSURLSession.sessionWithConfiguration(
            configuration = NSURLSessionConfiguration.defaultSessionConfiguration
        )

        for (point in activePoints) {
            val audioUrl = when (defaultVersion) {
                AudioVersion.FAST -> point.quickAudioUrl
                AudioVersion.FULL -> point.fullAudioUrl
            } ?: continue

            val fileName = "${point.id}.mp3"
            val audioDirURL = getAudioDirectory()
            val destPath = "${audioDirURL.path}/${fileName}"

            if (fileManager.fileExistsAtPath(destPath)) {
                _downloadProgress.update { current ->
                    current.copy(completed = current.completed + 1)
                }
                continue
            }

            val destFile = NSURL.fileURLWithPath(destPath)

            suspendCoroutine<Boolean> { cont ->
                val downloadTask = session.downloadTaskWithURL(NSURL.URLWithString(audioUrl)!!) { location, response, error ->
                    if (error != null) {
                        cont.resume(false)
                        return@downloadTaskWithURL
                    }

                    location?.let { downloadedFile ->
                        fileManager.moveItemAtURL(
                            srcURL = downloadedFile,
                            toURL = destFile,
                            error = null
                        )
                        cont.resume(true)
                    } ?: cont.resume(false)
                }

                downloadTask.resume()
            }

            _downloadProgress.update { current ->
                current.copy(completed = current.completed + 1)
            }
        }

        _downloadProgress.update { current ->
            current.copy(status = DownloadStatus.Completed)
        }
        updateCacheSize()
    }

    actual override suspend fun clearCache() {
        _downloadProgress.update { DownloadProgress(0, 0, DownloadStatus.Cleaning) }

        val audioDirURL = getAudioDirectory()
        fileManager.removeItemAtURL(
            url = audioDirURL,
            error = null
        )
        getAudioDirectory()

        _downloadProgress.update { DownloadProgress(0, 0, DownloadStatus.Idle) }
        _cacheSizeMb.update { 0.0 }
    }

    actual override suspend fun deleteRemovedAudios(
        previousPoints: List<String>,
        newPoints: List<String>
    ) {
        val removedPoints = previousPoints.filterNot { newPoints.contains(it) }

        val audioDirURL = getAudioDirectory()
        removedPoints.forEach { pointId ->
            val fileURL = audioDirURL.URLByAppendingPathComponent("$pointId.mp3")
            fileManager.removeItemAtURL(fileURL, error = null)
        }

        updateCacheSize()
    }

    private fun updateCacheSize() {
        val audioDirURL = getAudioDirectory()
        if (fileManager.fileExistsAtPath(audioDirURL.path!!)) {
            val enumerator = fileManager.enumeratorAtURL(
                url = audioDirURL,
                includingPropertiesForKeys = listOf(NSFileManager.NSFileSize),
                options = 0,
                error = null
            )
            var totalBytes = 0.0
            while (enumerator?.nextObject() != null) {
                val currentURL = enumerator.currentURL as NSURL
                val fileAttrs = fileManager.attributesOfItemAtPath(currentURL.path!!, null)
                (fileAttrs?.get(NSFileManager.NSFileSize) as? NSNumber)?.let {
                    totalBytes += it.doubleValue
                }
            }
            _cacheSizeMb.update { (totalBytes / (1024.0 * 1024.0)) }
        } else {
            _cacheSizeMb.update { 0.0 }
        }
    }
}

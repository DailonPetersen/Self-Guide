package com.selfguide.data.local

import com.selfguide.domain.model.AudioDownloadError
import com.selfguide.domain.model.AudioDownloadException
import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.DownloadProgress
import com.selfguide.domain.model.DownloadStatus
import com.selfguide.domain.model.TouristSpot
import com.selfguide.domain.model.audioUrl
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
import platform.Foundation.NSHTTPURLResponse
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

    actual override suspend fun download(
        pointId: String,
        version: AudioVersion,
        url: String,
        contentHash: String?,
        onProgress: (Int) -> Unit
    ): Result<String> {
        val destPath = getAudioFilePath(pointId, version, url, contentHash)
        if (fileManager.fileExistsAtPath(destPath)) return Result.success(destPath)
        val source = NSURL.URLWithString(url)
            ?: return Result.failure(AudioDownloadException(AudioDownloadError.NOT_FOUND))
        getAudioDirectory()

        val session = NSURLSession.sessionWithConfiguration(
            configuration = NSURLSessionConfiguration.defaultSessionConfiguration
        )
        val failure = suspendCoroutine<AudioDownloadError?> { cont ->
            val downloadTask = session.downloadTaskWithURL(source) { location, response, error ->
                val status = (response as? NSHTTPURLResponse)?.statusCode?.toInt()
                when {
                    error != null -> cont.resume(AudioDownloadError.NO_CONNECTION)
                    status != null && status in 400..499 -> cont.resume(AudioDownloadError.NOT_FOUND)
                    location == null || status != 200 -> cont.resume(AudioDownloadError.FAILED)
                    fileManager.moveItemAtURL(location, NSURL.fileURLWithPath(destPath), null) -> cont.resume(null)
                    else -> cont.resume(AudioDownloadError.FAILED)
                }
            }
            downloadTask.resume()
        }
        if (failure != null) return Result.failure(AudioDownloadException(failure))
        deleteOlderRevisions(destPath.substringAfterLast('/'))
        updateCacheSize()
        return Result.success(destPath)
    }

    actual override suspend fun startDownloadForPoints(
        points: List<TouristSpot>,
        offlineMode: Boolean,
        defaultVersion: AudioVersion
    ): List<String> {
        val activePoints = points.filter { it.isActive }
        if (!offlineMode || activePoints.isEmpty()) {
            _downloadProgress.update { DownloadProgress(0, 0, DownloadStatus.Idle) }
            return emptyList()
        }

        _downloadProgress.update { DownloadProgress(0, activePoints.size, DownloadStatus.Downloading) }

        val available = mutableListOf<String>()
        for (point in activePoints) {
            val url = point.audioUrl(defaultVersion) ?: continue
            if (download(point.id, defaultVersion, url, point.contentHash, onProgress = {}).isSuccess) {
                available += point.id
                _downloadProgress.update { it.copy(completed = available.size) }
            }
        }

        _downloadProgress.update { it.copy(status = DownloadStatus.Completed) }
        return available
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

    actual override suspend fun deleteAudio(pointId: String, version: AudioVersion, url: String, contentHash: String?) {
        fileManager.removeItemAtPath(getAudioFilePath(pointId, version, url, contentHash), error = null)
        updateCacheSize()
    }

    actual override suspend fun deleteAudiosExcept(pointIds: List<String>) {
        val directory = getAudioDirectory().path ?: return
        fileManager.contentsOfDirectoryAtPath(directory, error = null)
            ?.filterIsInstance<String>()
            ?.filter { name -> pointIds.none { name.startsWith("${it}_") } }
            ?.forEach { fileManager.removeItemAtPath("$directory/$it", error = null) }
        updateCacheSize()
    }

    private fun deleteOlderRevisions(currentName: String) {
        val directory = getAudioDirectory().path ?: return
        fileManager.contentsOfDirectoryAtPath(directory, error = null)
            ?.filterIsInstance<String>()
            ?.filter { isOlderRevision(it, currentName) }
            ?.forEach { fileManager.removeItemAtPath("$directory/$it", error = null) }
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

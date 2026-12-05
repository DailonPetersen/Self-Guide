package com.selfguide.data.local

import android.content.Context
import android.util.Log
import com.selfguide.domain.model.AudioDownloadError
import com.selfguide.domain.model.AudioDownloadException
import com.selfguide.domain.model.AudioVersion
import com.selfguide.domain.model.DownloadProgress
import com.selfguide.domain.model.DownloadStatus
import com.selfguide.domain.model.TouristSpot
import com.selfguide.domain.model.audioUrl
import com.selfguide.domain.repository.AudioCacheManager
import com.selfguide.domain.repository.AudioDownloader
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.contentLength
import io.ktor.http.isSuccess
import io.ktor.utils.io.readAvailable
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

private const val TIMEOUT_MS = 15_000
private const val TAG = "Audio"

actual class AudioDownloadManagerImpl(private val context: Context) : AudioDownloader, AudioCacheManager {
    actual constructor() : this(AndroidPreferences.getContext()!!)

    private val _downloadProgress = MutableStateFlow(DownloadProgress(0, 0, DownloadStatus.Idle))
    actual override val downloadProgress: StateFlow<DownloadProgress> = _downloadProgress.asStateFlow()

    private val _cacheSizeMb = MutableStateFlow(0.0)
    actual override val cacheSizeMb: Flow<Double> = _cacheSizeMb

    // Not the system DownloadManager: without network it waits instead of failing.
    private val client by lazy {
        HttpClient(Android) {
            engine {
                connectTimeout = TIMEOUT_MS
                socketTimeout = TIMEOUT_MS
            }
        }
    }

    actual override suspend fun download(
        pointId: String,
        version: AudioVersion,
        url: String,
        contentHash: String?,
        onProgress: (Int) -> Unit
    ): Result<String> = withContext(Dispatchers.IO) {
        val target = File(getAudioFilePath(pointId, version, url, contentHash))
        if (target.isFile) return@withContext Result.success(target.absolutePath)

        // Written aside and renamed at the end: an interrupted download is never taken as cached.
        var partial: File? = null
        try {
            target.parentFile?.mkdirs()
            val file = File.createTempFile("${pointId}_", ".part", target.parentFile)
            partial = file
            client.prepareGet(url).execute { response -> save(response, file, onProgress) }
            if (!file.renameTo(target)) throw AudioDownloadException(AudioDownloadError.FAILED)
            deleteOlderRevisions(target)
            updateCacheSize()
            Log.d(TAG, "Downloaded ${target.name}")
            Result.success(target.absolutePath)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val failure = e as? AudioDownloadException ?: AudioDownloadException(
                // Local file errors are already wrapped, so what is left of IO is the network.
                if (e is IOException) AudioDownloadError.NO_CONNECTION else AudioDownloadError.FAILED
            )
            Log.w(TAG, "Download of ${target.name} failed: ${failure.reason} (${e.javaClass.simpleName})")
            Result.failure(failure)
        } finally {
            partial?.delete()
        }
    }

    private suspend fun save(response: HttpResponse, file: File, onProgress: (Int) -> Unit) {
        if (!response.status.isSuccess()) {
            Log.w(TAG, "Audio request answered ${response.status.value}")
            // Storage answers 400 or 404 for a missing object.
            throw AudioDownloadException(
                if (response.status.value in 400..499) AudioDownloadError.NOT_FOUND else AudioDownloadError.FAILED
            )
        }
        val total = response.contentLength()
        val channel = response.bodyAsChannel()
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var written = 0L
        var lastPercent = -1
        local { FileOutputStream(file) }.use { output ->
            while (true) {
                val read = channel.readAvailable(buffer, 0, buffer.size)
                if (read == -1) break
                local { output.write(buffer, 0, read) }
                written += read
                if (total != null && total > 0) {
                    val percent = (written * 100 / total).toInt().coerceAtMost(100)
                    if (percent != lastPercent) {
                        lastPercent = percent
                        onProgress(percent)
                    }
                }
            }
        }
        // A connection closed early must not leave a truncated file.
        if (written == 0L || (total != null && written < total)) {
            throw AudioDownloadException(AudioDownloadError.NO_CONNECTION)
        }
    }

    private inline fun <T> local(block: () -> T): T =
        try {
            block()
        } catch (e: IOException) {
            throw AudioDownloadException(AudioDownloadError.FAILED)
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
        var lastError: String? = null
        for (point in activePoints) {
            val url = point.audioUrl(defaultVersion) ?: continue
            val failure = download(point.id, defaultVersion, url, point.contentHash, onProgress = {}).exceptionOrNull()
            if (failure == null) {
                available += point.id
                _downloadProgress.update { it.copy(completed = available.size) }
            } else {
                lastError = "Failed to download audio for ${point.name}"
                // One missing file does not stop the others; no network does.
                if ((failure as? AudioDownloadException)?.reason == AudioDownloadError.NO_CONNECTION) break
            }
        }

        _downloadProgress.update {
            it.copy(
                status = if (lastError == null) DownloadStatus.Completed else DownloadStatus.Error,
                lastError = lastError
            )
        }
        Log.d(TAG, "Offline download: ${available.size} of ${activePoints.size} available")
        return available
    }

    actual override suspend fun clearCache() {
        _downloadProgress.update { DownloadProgress(0, 0, DownloadStatus.Cleaning) }
        withContext(Dispatchers.IO) {
            audioDirectory(context).listFiles()?.forEach { it.delete() }
            updateCacheSize()
        }
        _downloadProgress.update { DownloadProgress(0, 0, DownloadStatus.Idle) }
    }

    actual override suspend fun deleteAudio(pointId: String, version: AudioVersion, url: String, contentHash: String?) {
        withContext(Dispatchers.IO) {
            File(getAudioFilePath(pointId, version, url, contentHash)).delete()
            updateCacheSize()
        }
    }

    actual override suspend fun deleteAudiosExcept(pointIds: List<String>) {
        withContext(Dispatchers.IO) {
            audioDirectory(context).listFiles()
                ?.filter { file -> pointIds.none { file.name.startsWith("${it}_") } }
                ?.forEach {
                    if (it.delete()) Log.d(TAG, "Deleted ${it.name}")
                }
            updateCacheSize()
        }
    }

    // Only after the new file is in place, so a failed download keeps what was there.
    private fun deleteOlderRevisions(current: File) {
        current.parentFile?.listFiles()
            ?.filter { isOlderRevision(it.name, current.name) }
            ?.forEach {
                if (it.delete()) Log.d(TAG, "Deleted ${it.name}")
            }
    }

    private fun updateCacheSize() {
        val totalBytes = audioDirectory(context).listFiles()?.sumOf { it.length() } ?: 0L
        _cacheSizeMb.value = totalBytes / (1024.0 * 1024.0)
    }
}

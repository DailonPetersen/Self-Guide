package com.selfguide.data.local

import android.content.Context
import com.selfguide.domain.model.AudioVersion
import java.io.File

private var appContext: Context? = null

fun initAudioHelper(context: Context) {
    appContext = context.applicationContext
}

internal fun audioDirectory(context: Context): File = File(context.filesDir, "audio")

actual fun getAudioFilePath(pointId: String, version: AudioVersion, url: String, contentHash: String?): String {
    val context = appContext ?: throw IllegalStateException("Audio helper not initialized. Call initAudioHelper() first.")
    return File(audioDirectory(context), audioFileName(pointId, version, url, contentHash)).absolutePath
}

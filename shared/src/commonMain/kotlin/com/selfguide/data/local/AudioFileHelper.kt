package com.selfguide.data.local

import com.selfguide.domain.model.AudioVersion

expect fun getAudioFilePath(pointId: String, version: AudioVersion, url: String, contentHash: String?): String

/**
 * One file per point and version. The URL and the content hash are part of the name, so a point
 * whose content changed is downloaded again, even at the same URL.
 */
internal fun audioFileName(pointId: String, version: AudioVersion, url: String, contentHash: String?): String {
    val versionName = when (version) {
        AudioVersion.FAST -> "rapido"
        AudioVersion.FULL -> "completo"
    }
    val revision = "$url|${contentHash.orEmpty()}".hashCode().toUInt().toString(16)
    return "${pointId}_${versionName}_$revision.mp3"
}

/** Whether [fileName] is a file of the same point and version as [currentName], from an older revision. */
internal fun isOlderRevision(fileName: String, currentName: String): Boolean =
    fileName != currentName && fileName.endsWith(".mp3") &&
        // The trailing separator keeps point "1" apart from point "11".
        fileName.startsWith(currentName.substringBeforeLast('_') + "_")

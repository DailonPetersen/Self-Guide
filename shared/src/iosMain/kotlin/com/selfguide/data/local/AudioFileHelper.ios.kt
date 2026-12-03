package com.selfguide.data.local

import com.selfguide.domain.model.AudioVersion
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSString
import platform.Foundation.NSUserDomainMask
import platform.Foundation.stringByAppendingPathComponent

actual fun getAudioFilePath(pointId: String, version: AudioVersion, url: String, contentHash: String?): String {
    val directories = NSSearchPathForDirectoriesInDomains(
        directory = NSDocumentDirectory,
        domainMask = NSUserDomainMask,
        expandTilde = true
    )
    val documentsDir = directories.first() as NSString
    return "${documentsDir.stringByAppendingPathComponent("audio")}/${audioFileName(pointId, version, url, contentHash)}"
}

package com.selfguide.data.local

import com.selfguide.domain.repository.AudioFileLocator

class AudioFileLocatorImpl : AudioFileLocator {
    override fun getAudioFilePath(pointId: String): String =
        com.selfguide.data.local.getAudioFilePath(pointId)
}

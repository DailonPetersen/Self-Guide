package com.selfguide.domain.repository

interface AudioFileLocator {

    fun getAudioFilePath(pointId: String): String
}

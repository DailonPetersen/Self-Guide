package com.selfguide.presentation.ui.points

sealed interface PointAudioPlayerIntent {
    data class Download(val url: String, val pointId: String) : PointAudioPlayerIntent
    data class TogglePlayback(val pointId: String) : PointAudioPlayerIntent
    data object Pause : PointAudioPlayerIntent
    data object Stop : PointAudioPlayerIntent
}

package com.selfguide.presentation.ui.points

sealed interface PointAudioPlayerIntent {
    /** Plays, pauses or resumes; after a failure, tries again. */
    data object TogglePlayback : PointAudioPlayerIntent
    data object Stop : PointAudioPlayerIntent
    /** Plays the other version, downloading it if needed. */
    data object SwitchVersion : PointAudioPlayerIntent
    /** The screen is gone: frees the native player. */
    data object Release : PointAudioPlayerIntent
}

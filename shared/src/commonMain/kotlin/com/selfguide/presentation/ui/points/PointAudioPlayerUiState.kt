package com.selfguide.presentation.ui.points

import com.selfguide.domain.model.AudioState

data class PointAudioPlayerUiState(
    val audioState: AudioState = AudioState.Idle,
    val currentPosition: Long = 0L,
    val duration: Long = 0L,
    val sliderPosition: Float = 0f
)

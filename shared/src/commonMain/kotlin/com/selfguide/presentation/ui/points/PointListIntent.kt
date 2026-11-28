package com.selfguide.presentation.ui.points

sealed interface PointListIntent {
    data class LoadPoints(
        val userId: String,
        val latitude: Double,
        val longitude: Double,
        val language: String = "pt-BR"
    ) : PointListIntent
}

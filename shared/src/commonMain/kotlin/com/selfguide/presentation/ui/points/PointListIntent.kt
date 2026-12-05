package com.selfguide.presentation.ui.points

sealed interface PointListIntent {
    data object Retry : PointListIntent
}

package com.selfguide.presentation.ui.points

sealed interface PointDetailIntent {
    data object MarkConsumed : PointDetailIntent
    data object OpenReport : PointDetailIntent
    data object DismissReport : PointDetailIntent
    data object SubmitReport : PointDetailIntent
}

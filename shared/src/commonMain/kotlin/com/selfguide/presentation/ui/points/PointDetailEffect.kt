package com.selfguide.presentation.ui.points

sealed interface PointDetailEffect {
    data object MarkConsumed : PointDetailEffect
    data object ReportIssue : PointDetailEffect
}

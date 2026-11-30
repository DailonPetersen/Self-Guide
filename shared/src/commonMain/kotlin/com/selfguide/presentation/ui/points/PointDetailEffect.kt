package com.selfguide.presentation.ui.points

sealed interface PointDetailEffect {
    /** The point was marked as consumed. */
    data object Consumed : PointDetailEffect
    data object ReportIssue : PointDetailEffect
}

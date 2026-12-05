package com.selfguide.presentation.ui.points

sealed interface PointDetailEffect {
    /** The point was marked as consumed. */
    data object Consumed : PointDetailEffect
    data object ReportIssue : PointDetailEffect
    /** A premium point does not open; the list shows it with its lock. */
    data object Locked : PointDetailEffect
}

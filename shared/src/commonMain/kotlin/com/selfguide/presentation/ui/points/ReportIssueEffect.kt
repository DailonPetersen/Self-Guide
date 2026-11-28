package com.selfguide.presentation.ui.points

sealed interface ReportIssueEffect {
    data class Submit(val category: ReportCategory, val notes: String?) : ReportIssueEffect
}

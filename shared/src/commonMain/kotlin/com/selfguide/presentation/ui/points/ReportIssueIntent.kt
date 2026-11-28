package com.selfguide.presentation.ui.points

sealed interface ReportIssueIntent {
    data class SelectCategory(val category: ReportCategory) : ReportIssueIntent
    data class ChangeNotes(val notes: String) : ReportIssueIntent
    data object Submit : ReportIssueIntent
}

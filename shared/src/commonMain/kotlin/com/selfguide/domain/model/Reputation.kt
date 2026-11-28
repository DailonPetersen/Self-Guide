package com.selfguide.domain.model

data class UserReputation(
    val reputationPoints: Int,
    val totalValidReports: Int,
    val badges: List<Badge>
)

data class Badge(
    val name: String,
    val description: String,
    val level: Int
)
package com.selfguide.domain.model

data class TouristSpot(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val triggerRadiusMeters: Int,
    val primaryCategory: String?,
    val placeId: String?,
    val contentHash: String?,
    val status: String,
    val language: String?,
    val localizedTitle: String?,
    val quickScript: String?,
    val fullScript: String?,
    val quickAudioUrl: String?,
    val fullAudioUrl: String?,
    val imageUrl: String?,
    val openingHours: String?,
    val ticketCost: String?,
    val categories: List<String>,
    val sourceUrl: String?,
    /** `null` when unknown: the local cache does not store distances. */
    val distanceMeters: Long?,
    val rank: Long,
    val isPremium: Boolean,
    val isActive: Boolean
)
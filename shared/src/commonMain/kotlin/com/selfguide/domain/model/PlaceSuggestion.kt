package com.selfguide.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class PlaceSuggestion(
    val placeId: String,
    val name: String,
    val address: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null
)

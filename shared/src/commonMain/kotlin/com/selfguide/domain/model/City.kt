package com.selfguide.domain.model

/** City chosen by the user; its coordinates are the center of the point search. */
data class City(
    val name: String,
    val latitude: Double,
    val longitude: Double
)

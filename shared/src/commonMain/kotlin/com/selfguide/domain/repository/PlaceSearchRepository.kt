package com.selfguide.domain.repository

import com.selfguide.domain.model.PlaceSuggestion

interface PlaceSearchRepository {
    suspend fun search(input: String): List<PlaceSuggestion>

    /** Like [search], restricted to cities. */
    suspend fun searchCities(input: String): List<PlaceSuggestion>
    suspend fun getPlaceDetails(placeId: String): PlaceSuggestion?
}

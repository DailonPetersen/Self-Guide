package com.selfguide.data.remote

import com.selfguide.domain.model.PlaceSuggestion

interface PlaceSearchDataSource {
    suspend fun search(input: String): List<PlaceSuggestion>
    suspend fun searchCities(input: String): List<PlaceSuggestion>
    suspend fun getPlaceDetails(placeId: String): PlaceSuggestion?
}

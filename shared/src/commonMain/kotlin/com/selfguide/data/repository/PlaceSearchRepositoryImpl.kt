package com.selfguide.data.repository

import com.selfguide.data.remote.PlaceSearchDataSource
import com.selfguide.domain.model.PlaceSuggestion
import com.selfguide.domain.repository.PlaceSearchRepository

class PlaceSearchRepositoryImpl(
    private val remoteDataSource: PlaceSearchDataSource
) : PlaceSearchRepository {
    override suspend fun search(input: String): List<PlaceSuggestion> = remoteDataSource.search(input)

    override suspend fun searchCities(input: String): List<PlaceSuggestion> =
        remoteDataSource.searchCities(input)

    override suspend fun getPlaceDetails(placeId: String): PlaceSuggestion? =
        remoteDataSource.getPlaceDetails(placeId)
}

package com.selfguide.presentation.ui.city

import com.selfguide.domain.model.City
import com.selfguide.domain.model.PlaceSuggestion
import com.selfguide.domain.repository.AppSettingsStore
import com.selfguide.domain.repository.PlaceSearchRepository
import com.selfguide.domain.usecase.LoadCityPointsUseCase
import com.selfguide.platform.debugUserId
import com.selfguide.presentation.mvi.MviViewModel
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

class CitySearchViewModel(
    private val placeSearchRepository: PlaceSearchRepository,
    private val loadCityPoints: LoadCityPointsUseCase,
    private val settingsStore: AppSettingsStore
) : MviViewModel<CitySearchUiState, CitySearchIntent, Nothing>(CitySearchUiState()) {

    private var searchJob: Job? = null

    // Starts with the city chosen before, if any.
    private var loadJob: Job? = scope.launch {
        settingsStore.getSelectedCity()?.let { loadPoints(it) }
    }

    override fun onIntent(intent: CitySearchIntent) {
        when (intent) {
            is CitySearchIntent.ChangeQuery -> changeQuery(intent.query)
            is CitySearchIntent.SelectCity -> selectCity(intent.suggestion)
            CitySearchIntent.RetryPoints -> retryPoints()
        }
    }

    // Replaces the previous search: only the latest query stays in flight.
    private fun changeQuery(query: String) {
        if (query == uiState.value.query) return
        updateState { it.copy(query = query, suggestions = emptyList(), error = it.error.keptWhileTyping()) }
        searchJob?.cancel()
        if (query.length < MIN_QUERY_LENGTH) return
        searchJob = scope.launch {
            try {
                val suggestions = placeSearchRepository.searchCities(query)
                ensureActive()
                updateState {
                    it.copy(
                        suggestions = suggestions,
                        error = if (suggestions.isEmpty()) CitySearchError.NO_CITY_FOUND else it.error
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("City search failed: ${e.message}")
                updateState { it.copy(error = CitySearchError.SEARCH_FAILED) }
            }
        }
    }

    // A failed load stays on screen, with its retry button, while the user types.
    private fun CitySearchError?.keptWhileTyping(): CitySearchError? =
        takeIf { it == CitySearchError.POINTS_FAILED }

    private fun selectCity(suggestion: PlaceSuggestion) {
        searchJob?.cancel()
        loadJob?.cancel()
        loadJob = scope.launch {
            updateState { it.copy(isLoading = true, error = null) }
            val city = try {
                placeSearchRepository.getPlaceDetails(suggestion.placeId)?.toCity()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("City details failed: ${e.message}")
                null
            }
            if (city == null) {
                // The suggestions stay on screen, so the user can tap again.
                updateState { it.copy(isLoading = false, error = CitySearchError.CITY_UNAVAILABLE) }
                return@launch
            }
            updateState { it.copy(query = "", suggestions = emptyList()) }
            loadPoints(city)
        }
    }

    private fun retryPoints() {
        val city = uiState.value.city ?: return
        loadJob?.cancel()
        loadJob = scope.launch { loadPoints(city) }
    }

    private suspend fun loadPoints(city: City) {
        updateState { it.copy(city = city, points = emptyList(), isLoading = true, error = null) }
        // There is no login yet: only the debug build has a user.
        val userId = debugUserId
        val result = userId?.let { loadCityPoints(it, city) }
        result?.exceptionOrNull()?.let { if (it is CancellationException) throw it }
        val points = result?.getOrNull()
        updateState {
            it.copy(
                points = points.orEmpty(),
                isLoading = false,
                error = if (points == null) CitySearchError.POINTS_FAILED else null
            )
        }
    }

    private fun PlaceSuggestion.toCity(): City? {
        val latitude = latitude ?: return null
        val longitude = longitude ?: return null
        return City(name, latitude, longitude)
    }

    private companion object {
        const val MIN_QUERY_LENGTH = 3
    }
}

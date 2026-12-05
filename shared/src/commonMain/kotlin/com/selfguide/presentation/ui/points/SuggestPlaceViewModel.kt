package com.selfguide.presentation.ui.points

import com.selfguide.domain.model.PlaceSuggestion
import com.selfguide.domain.repository.PlaceSearchRepository
import com.selfguide.domain.repository.SuggestionResult
import com.selfguide.domain.usecase.SubmitSuggestionUseCase
import com.selfguide.presentation.mvi.MviViewModel
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class SuggestPlaceViewModel(
    private val placeSearchRepository: PlaceSearchRepository,
    private val submitSuggestionUseCase: SubmitSuggestionUseCase
) : MviViewModel<SuggestPlaceUiState, SuggestPlaceIntent, Nothing>(SuggestPlaceUiState()) {

    private var searchJob: Job? = null

    override fun onIntent(intent: SuggestPlaceIntent) {
        when (intent) {
            is SuggestPlaceIntent.ChangeQuery -> changeQuery(intent.query)
            is SuggestPlaceIntent.SelectPlace -> submit(intent.place, intent.userId, intent.accessToken)
        }
    }

    private fun changeQuery(query: String) {
        val changed = query != uiState.value.query
        updateState { it.copy(query = query, message = null) }
        if (changed) search(query)
    }

    // Replaces the previous search: only the latest query stays in flight.
    private fun search(query: String) {
        searchJob?.cancel()
        searchJob = scope.launch(Dispatchers.Main) {
            if (query.length < MIN_QUERY_LENGTH) {
                updateState { it.copy(suggestions = emptyList()) }
                return@launch
            }
            updateState { it.copy(isSearching = true) }
            try {
                val suggestions = placeSearchRepository.search(query)
                updateState { it.copy(suggestions = suggestions) }
            } catch (e: Exception) {
                updateState { it.copy(suggestions = emptyList()) }
            } finally {
                updateState { it.copy(isSearching = false) }
            }
        }
    }

    private fun submit(place: PlaceSuggestion, userId: String?, accessToken: String?) {
        scope.launch(Dispatchers.Main) {
            if (userId == null || accessToken == null) {
                updateState { it.copy(message = SuggestPlaceMessage.SIGN_IN_AGAIN) }
                return@launch
            }

            updateState { it.copy(isSubmitting = true, message = null) }
            try {
                val details = try {
                    placeSearchRepository.getPlaceDetails(place.placeId)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    null
                }
                val latitude = details?.latitude
                val longitude = details?.longitude
                if (details == null || latitude == null || longitude == null) {
                    updateState { it.copy(message = SuggestPlaceMessage.LOCATION_UNAVAILABLE) }
                    return@launch
                }

                val result = submitSuggestionUseCase(
                    accessToken = accessToken,
                    userId = userId,
                    placeId = details.placeId,
                    name = details.name,
                    latitude = latitude,
                    longitude = longitude
                )

                val message = when (result) {
                    SuggestionResult.ALREADY_IN_GUIDE -> SuggestPlaceMessage.ALREADY_IN_GUIDE
                    SuggestionResult.CREATED -> SuggestPlaceMessage.CREATED
                    SuggestionResult.VOTED -> SuggestPlaceMessage.VOTED
                    SuggestionResult.ALREADY_VOTED -> SuggestPlaceMessage.ALREADY_VOTED
                    SuggestionResult.ERROR -> SuggestPlaceMessage.SEND_FAILED
                }
                updateState { it.copy(message = message) }

                if (result == SuggestionResult.CREATED || result == SuggestionResult.VOTED) {
                    updateState { it.copy(query = "", suggestions = emptyList()) }
                    search("")
                }
            } finally {
                updateState { it.copy(isSubmitting = false) }
            }
        }
    }

    private companion object {
        const val MIN_QUERY_LENGTH = 3
    }
}

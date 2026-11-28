package com.selfguide.presentation.ui.points

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.selfguide.places.PlaceSuggestion
import com.selfguide.places.PlacesAutocompleteClient
import com.selfguide.domain.repository.SuggestionRepository
import com.selfguide.domain.repository.SuggestionResult
import com.selfguide.presentation.strings.LocalStrings
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuggestPlaceBottomSheet(
    placesClient: PlacesAutocompleteClient,
    suggestionRepository: SuggestionRepository,
    userId: String?,
    accessToken: String?,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    var query by remember { mutableStateOf("") }
    var suggestions by remember { mutableStateOf(emptyList<PlaceSuggestion>()) }
    var isSearching by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(query) {
        if (query.length < 3) {
            suggestions = emptyList()
            return@LaunchedEffect
        }
        isSearching = true
        try {
            suggestions = placesClient.search(query)
        } catch (e: Exception) {
            suggestions = emptyList()
        } finally {
            isSearching = false
        }
    }

    suspend fun submitSuggestion(place: PlaceSuggestion) {
        val currentUserId = userId
        val token = accessToken
        if (currentUserId == null || token == null) {
            message = strings.couldNotSendSignInAgain
            return
        }

        isSubmitting = true
        message = null
        try {
            val details = placesClient.getPlaceDetails(place.placeId)
            if (details == null || details.latitude == null || details.longitude == null) {
                message = strings.couldNotGetLocation
                return
            }

            val result = suggestionRepository.submitSuggestion(
                accessToken = token,
                userId = currentUserId,
                placeId = details.placeId,
                name = details.name,
                latitude = details.latitude,
                longitude = details.longitude
            )

            message = when (result) {
                SuggestionResult.ALREADY_IN_GUIDE -> strings.placeAlreadyInGuide
                SuggestionResult.CREATED -> strings.suggestionSentThanks
                SuggestionResult.VOTED -> strings.voteRegistered
                SuggestionResult.ALREADY_VOTED -> strings.alreadySupportedSuggestion
                SuggestionResult.ERROR -> strings.couldNotSendTryAgain
            }

            if (result == SuggestionResult.CREATED || result == SuggestionResult.VOTED) {
                suggestions = emptyList()
                query = ""
            }
        } finally {
            isSubmitting = false
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = strings.suggestPlaceTitle,
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = strings.suggestPlaceDesc,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it; message = null },
                label = { Text(strings.nameOrAddress) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                trailingIcon = {
                    if (isSearching) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp)) {
                items(suggestions) { place ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isSubmitting) {
                                scope.launch { submitSuggestion(place) }
                            }
                            .padding(vertical = 10.dp, horizontal = 4.dp)
                    ) {
                        Text(text = place.name, style = MaterialTheme.typography.bodyLarge)
                        if (place.address.isNotBlank()) {
                            Text(text = place.address, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    HorizontalDivider()
                }
            }

            message?.let {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                Text(strings.close)
            }
        }
    }
}
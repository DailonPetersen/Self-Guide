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
import com.selfguide.presentation.strings.LocalStrings
import com.selfguide.presentation.strings.SelfGuideStrings
import kotlinx.coroutines.Dispatchers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuggestPlaceBottomSheet(
    viewModel: SuggestPlaceViewModel,
    userId: String?,
    accessToken: String?,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    // Immediate dispatch keeps the text field in step with what is being typed.
    val uiState by viewModel.uiState.collectAsState(Dispatchers.Main.immediate)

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
                value = uiState.query,
                onValueChange = { viewModel.onIntent(SuggestPlaceIntent.ChangeQuery(it)) },
                label = { Text(strings.nameOrAddress) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                trailingIcon = {
                    if (uiState.isSearching) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp)) {
                items(uiState.suggestions) { place ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !uiState.isSubmitting) {
                                viewModel.onIntent(
                                    SuggestPlaceIntent.SelectPlace(place, userId, accessToken)
                                )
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

            uiState.message?.let {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = it.text(strings),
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

private fun SuggestPlaceMessage.text(strings: SelfGuideStrings): String = when (this) {
    SuggestPlaceMessage.SIGN_IN_AGAIN -> strings.couldNotSendSignInAgain
    SuggestPlaceMessage.LOCATION_UNAVAILABLE -> strings.couldNotGetLocation
    SuggestPlaceMessage.ALREADY_IN_GUIDE -> strings.placeAlreadyInGuide
    SuggestPlaceMessage.CREATED -> strings.suggestionSentThanks
    SuggestPlaceMessage.VOTED -> strings.voteRegistered
    SuggestPlaceMessage.ALREADY_VOTED -> strings.alreadySupportedSuggestion
    SuggestPlaceMessage.SEND_FAILED -> strings.couldNotSendTryAgain
}

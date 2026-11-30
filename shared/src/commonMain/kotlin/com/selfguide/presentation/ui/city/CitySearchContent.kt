package com.selfguide.presentation.ui.city

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.selfguide.presentation.strings.LocalStrings
import com.selfguide.presentation.strings.SelfGuideStrings
import com.selfguide.presentation.ui.points.PointCard

/** City search and the points of the chosen city, used by the city mode and by the degraded mode. */
@Composable
fun CitySearchContent(
    viewModel: CitySearchViewModel,
    title: String,
    description: String,
    onOpenPoint: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(description, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = uiState.query,
            onValueChange = { viewModel.onIntent(CitySearchIntent.ChangeQuery(it)) },
            label = { Text(strings.citySearchLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (uiState.isResolvingCity || uiState.isLoadingPoints) CircularProgressIndicator()
        uiState.error?.let { error ->
            Text(error.message(strings), color = MaterialTheme.colorScheme.error)
        }
        if (uiState.pointsFailed) {
            Text(strings.cityPointsFailed, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = { viewModel.onIntent(CitySearchIntent.RetryPoints) }) {
                Text(strings.tryAgain)
            }
        }

        // The suggestions cover the city points while the user is searching.
        LazyColumn(modifier = Modifier.weight(1f)) {
            if (uiState.suggestions.isNotEmpty()) {
                items(uiState.suggestions, key = { it.placeId }) { suggestion ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.onIntent(CitySearchIntent.SelectCity(suggestion)) }
                            .padding(vertical = 12.dp)
                    ) {
                        Text(suggestion.name, style = MaterialTheme.typography.bodyLarge)
                        Text(suggestion.address, style = MaterialTheme.typography.bodySmall)
                    }
                    HorizontalDivider()
                }
            } else {
                uiState.city?.let { city ->
                    item {
                        Text(city.name, style = MaterialTheme.typography.titleMedium)
                        if (uiState.points.isEmpty() && !uiState.isLoadingPoints && !uiState.pointsFailed) {
                            Text(strings.cityNoPoints)
                        }
                    }
                }
                items(uiState.points, key = { it.id }) { point ->
                    // The distance here would be from the city center, not from the user.
                    PointCard(
                        point,
                        onOpen = onOpenPoint,
                        modifier = Modifier.padding(vertical = 4.dp),
                        showDistance = false
                    )
                }
            }
        }
    }
}

private fun CitySearchError.message(strings: SelfGuideStrings): String = when (this) {
    CitySearchError.SEARCH_FAILED -> strings.citySearchFailed
    CitySearchError.NO_CITY_FOUND -> strings.noCityFound
    CitySearchError.CITY_UNAVAILABLE -> strings.couldNotGetLocation
}

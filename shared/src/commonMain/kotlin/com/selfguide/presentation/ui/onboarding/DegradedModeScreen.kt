package com.selfguide.presentation.ui.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.selfguide.presentation.strings.LocalStrings

@Composable
fun DegradedModeScreen(
    viewModel: DegradedModeViewModel,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val currentOnOpenSettings by rememberUpdatedState(onOpenSettings)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                DegradedModeEffect.OpenSettings -> currentOnOpenSettings()
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        LocationBanner(onOpenSettings = { viewModel.onIntent(DegradedModeIntent.OpenSettings) })
        CitySearchContent(strings.manualSearchTitle, strings.manualSearchDesc)
    }
}

@Composable
private fun LocationBanner(onOpenSettings: () -> Unit) {
    val strings = LocalStrings.current
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                strings.enableLocationMessage,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onOpenSettings) {
                Text(strings.activateLocation)
            }
        }
    }
}

/** Entry point of the city search, used by the degraded mode and by the "choose a city" path. */
@Composable
fun CitySearchContent(title: String, description: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(16.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            description,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

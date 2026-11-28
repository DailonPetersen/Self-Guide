package com.selfguide.shared

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.selfguide.domain.repository.GeofenceOrchestrator
import com.selfguide.presentation.navigation.AppNavigation
import com.selfguide.presentation.navigation.Content
import com.selfguide.domain.repository.ReputationRepository
import com.selfguide.presentation.strings.ProvideStrings

@Composable
fun ComposeApp(
    onSignInClick: () -> Unit,
    geofenceOrchestrator: GeofenceOrchestrator,
    reputationRepository: ReputationRepository
) {
    AppNavigation.orchestrator = geofenceOrchestrator
    AppNavigation.reputationRepository = reputationRepository
    ProvideStrings {
        MaterialTheme {
            AppNavigation.Content()
        }
    }
}
package com.selfguide.shared

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.selfguide.geofence.GeofenceOrchestrator
import com.selfguide.navigation.AppNavigation
import com.selfguide.navigation.Content
import com.selfguide.domain.repository.ReputationRepository
import com.selfguide.strings.ProvideStrings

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
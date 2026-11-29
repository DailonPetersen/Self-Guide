package com.selfguide.shared

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.selfguide.domain.repository.GeofenceOrchestrator
import com.selfguide.presentation.navigation.AppNavigation
import com.selfguide.presentation.navigation.Content
import com.selfguide.domain.repository.ReputationRepository
import com.selfguide.presentation.strings.ProvideStrings
import com.selfguide.presentation.ui.permissions.PermissionRequester

@Composable
fun ComposeApp(
    onSignInClick: () -> Unit,
    geofenceOrchestrator: GeofenceOrchestrator,
    reputationRepository: ReputationRepository,
    permissionRequester: PermissionRequester
) {
    AppNavigation.orchestrator = geofenceOrchestrator
    AppNavigation.reputationRepository = reputationRepository
    AppNavigation.permissionRequester = permissionRequester
    ProvideStrings {
        MaterialTheme {
            Surface(modifier = Modifier.fillMaxSize()) {
                // Android 15 draws edge to edge: keeps the content out of the system bars.
                Box(modifier = Modifier.safeDrawingPadding()) {
                    AppNavigation.Content()
                }
            }
        }
    }
}
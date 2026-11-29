package com.selfguide.presentation.ui.permissions

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.selfguide.presentation.strings.LocalStrings

/** Draws nothing when there is no missing permission. [resumeCount] makes it check them again. */
@Composable
fun AutoAlertsBanner(
    viewModel: AutoAlertsViewModel,
    permissionRequester: PermissionRequester,
    resumeCount: Int,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(viewModel, resumeCount) {
        viewModel.onIntent(AutoAlertsIntent.Refresh(permissionRequester.hasNotificationPermission()))
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                AutoAlertsEffect.RequestBackgroundLocation -> permissionRequester.requestBackgroundLocation {
                    viewModel.onIntent(AutoAlertsIntent.BackgroundLocationResult(it))
                }
                AutoAlertsEffect.RequestNotifications -> permissionRequester.requestNotifications {
                    viewModel.onIntent(AutoAlertsIntent.NotificationsResult(it))
                }
                AutoAlertsEffect.OpenSettings -> onOpenSettings()
            }
        }
    }

    if (uiState.showBanner) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(strings.autoAlertsBannerMessage, style = MaterialTheme.typography.bodySmall)
                TextButton(
                    onClick = { viewModel.onIntent(AutoAlertsIntent.Enable) },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(strings.autoAlertsBannerButton)
                }
            }
        }
    }

    if (uiState.showBackgroundExplanation) {
        AlertDialog(
            onDismissRequest = { viewModel.onIntent(AutoAlertsIntent.DismissBackgroundExplanation) },
            title = { Text(strings.backgroundPermissionTitle) },
            text = { Text(strings.backgroundPermissionText) },
            confirmButton = {
                TextButton(onClick = { viewModel.onIntent(AutoAlertsIntent.ConfirmBackgroundExplanation) }) {
                    Text(strings.backgroundPermissionConfirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onIntent(AutoAlertsIntent.SkipBackgroundLocation) }) {
                    Text(strings.backgroundPermissionSkip)
                }
            }
        )
    }
}

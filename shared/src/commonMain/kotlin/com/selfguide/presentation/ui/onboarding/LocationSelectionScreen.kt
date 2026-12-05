package com.selfguide.presentation.ui.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.selfguide.presentation.strings.LocalStrings
import com.selfguide.presentation.ui.permissions.PermissionRequester
import com.selfguide.presentation.ui.permissions.PermissionResult

@Composable
fun LocationSelectionScreen(
    viewModel: LocationSelectionViewModel,
    permissionRequester: PermissionRequester,
    onUseCurrentLocation: () -> Unit,
    onSelectCity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val uiState by viewModel.uiState.collectAsState()
    val currentOnUseCurrentLocation by rememberUpdatedState(onUseCurrentLocation)
    val currentOnSelectCity by rememberUpdatedState(onSelectCity)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                LocationSelectionEffect.RequestLocationPermission -> permissionRequester.requestLocation { result ->
                    val granted = result == PermissionResult.GRANTED
                    viewModel.onIntent(LocationSelectionIntent.LocationPermissionResult(granted))
                }
                LocationSelectionEffect.RequestBackgroundPermission -> permissionRequester.requestBackgroundLocation {
                    viewModel.onIntent(LocationSelectionIntent.BackgroundPermissionResult)
                }
                LocationSelectionEffect.RequestNotificationPermission -> permissionRequester.requestNotifications {
                    viewModel.onIntent(LocationSelectionIntent.NotificationPermissionResult)
                }
                LocationSelectionEffect.UseCurrentLocation -> currentOnUseCurrentLocation()
                LocationSelectionEffect.SelectCity -> currentOnSelectCity()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = strings.howToExploreTitle,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            onClick = { viewModel.onIntent(LocationSelectionIntent.RequestCurrentLocation) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(strings.useCurrentLocation, style = MaterialTheme.typography.titleMedium)
                Text(
                    strings.currentLocationDesc,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            onClick = { viewModel.onIntent(LocationSelectionIntent.SelectCity) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(strings.chooseCity, style = MaterialTheme.typography.titleMedium)
                Text(
                    strings.chooseCityDesc,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        if (uiState.dialog == LocationDialog.LOCATION) {
            AlertDialog(
                onDismissRequest = { viewModel.onIntent(LocationSelectionIntent.DismissPermissionDialog) },
                title = { Text(strings.permissionDialogTitle) },
                text = { Text(strings.permissionDialogText) },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.onIntent(LocationSelectionIntent.ConfirmPermission)
                    }) {
                        Text(strings.permissionDialogConfirm)
                    }
                }
            )
        }

        if (uiState.dialog == LocationDialog.BACKGROUND_LOCATION) {
            AlertDialog(
                onDismissRequest = { viewModel.onIntent(LocationSelectionIntent.SkipBackgroundPermission) },
                title = { Text(strings.backgroundPermissionTitle) },
                text = { Text(strings.backgroundPermissionText) },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.onIntent(LocationSelectionIntent.ConfirmBackgroundPermission)
                    }) {
                        Text(strings.backgroundPermissionConfirm)
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        viewModel.onIntent(LocationSelectionIntent.SkipBackgroundPermission)
                    }) {
                        Text(strings.backgroundPermissionSkip)
                    }
                }
            )
        }
    }
}
package com.selfguide.presentation.ui.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.selfguide.presentation.strings.LocalStrings

@Composable
fun LocationSelectionScreen(
    onUseCurrentLocation: () -> Unit,
    onSelectCity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    var showPermissionDialog by remember { mutableStateOf(false) }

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
            onClick = { showPermissionDialog = true },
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
            onClick = onSelectCity,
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

        if (showPermissionDialog) {
            AlertDialog(
                onDismissRequest = { showPermissionDialog = false },
                title = { Text(strings.permissionDialogTitle) },
                text = { Text(strings.permissionDialogText) },
                confirmButton = {
                    TextButton(onClick = {
                        showPermissionDialog = false
                        onUseCurrentLocation()
                    }) {
                        Text(strings.permissionDialogConfirm)
                    }
                }
            )
        }
    }
}
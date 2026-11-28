package com.selfguide.presentation.ui.monetization

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.selfguide.presentation.strings.LocalStrings

@Composable
fun PaywallModal(
    viewModel: PaywallViewModel,
    purchaseSummary: PurchaseSummary,
    onDismiss: () -> Unit,
    onClose: () -> Unit
) {
    val strings = LocalStrings.current
    val uiState by viewModel.uiState.collectAsState()
    val summary = uiState.purchaseSummary
    val onUnlockCity = { viewModel.onIntent(PaywallIntent.UnlockCity) }
    val onUnlockLifetime = { viewModel.onIntent(PaywallIntent.UnlockLifetime) }

    LaunchedEffect(viewModel, purchaseSummary) {
        viewModel.onIntent(PaywallIntent.ShowSummary(purchaseSummary))
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .padding(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            summary.hasLifetime -> strings.fullAccess
                            summary.totalPurchases >= 2 -> strings.specialOffer
                            summary.totalPurchases == 1 -> strings.lifetimePass
                            else -> strings.unlockCityTitle
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onClose) {
                        Text("✕", style = MaterialTheme.typography.titleMedium)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                when {
                    summary.hasLifetime -> {
                        LifetimeContent(onUnlockLifetime = onUnlockLifetime)
                    }
                    summary.totalPurchases >= 2 -> {
                        AggressiveUpgradeContent(onUnlockLifetime = onUnlockLifetime)
                    }
                    summary.totalPurchases == 1 -> {
                        SecondPurchaseContent(onUnlockLifetime = onUnlockLifetime)
                    }
                    else -> {
                        NewUserContent(
                            onUnlockCity = onUnlockCity,
                            onUnlockLifetime = onUnlockLifetime
                        )
                    }
                }

                uiState.errorMessage?.let { message ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun NewUserContent(onUnlockCity: () -> Unit, onUnlockLifetime: () -> Unit) {
    val strings = LocalStrings.current
    Text(
        text = strings.acquireCityDesc,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(bottom = 16.dp)
    )
    Spacer(modifier = Modifier.height(8.dp))
    Button(
        onClick = onUnlockCity,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(strings.unlockCityButton, fontWeight = FontWeight.Bold)
            Text(strings.cityPrice, style = MaterialTheme.typography.bodyMedium)
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedButton(
        onClick = onUnlockLifetime,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(strings.lifetimePassButton, fontWeight = FontWeight.Bold)
            Text(strings.lifetimePrice, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SecondPurchaseContent(onUnlockLifetime: () -> Unit) {
    val strings = LocalStrings.current
    Text(
        text = strings.congratsFirstPurchase,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(bottom = 16.dp)
    )
    Button(
        onClick = onUnlockLifetime,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(strings.exclusiveDiscount, fontWeight = FontWeight.Bold)
            Text(strings.discountPrice, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun AggressiveUpgradeContent(onUnlockLifetime: () -> Unit) {
    val strings = LocalStrings.current
    Text(
        text = strings.unlockedSeveralCities,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(bottom = 16.dp)
    )
    Button(
        onClick = onUnlockLifetime,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(strings.upgradeToLifetime, fontWeight = FontWeight.Bold)
            Text(strings.upgradePrice, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun LifetimeContent(onUnlockLifetime: () -> Unit) {
    val strings = LocalStrings.current
    Text(
        text = strings.hasLifetimeAccess,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(bottom = 16.dp)
    )
    OutlinedButton(
        onClick = onUnlockLifetime,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(strings.manageSubscription)
    }
}
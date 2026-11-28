package com.selfguide.presentation.ui.points

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.selfguide.presentation.strings.LocalStrings
import kotlinx.coroutines.Dispatchers

enum class ReportCategory(val label: String, val severity: String, val threshold: Int) {
    PERMANENTLY_CLOSED("Permanently closed", "critical", 1),
    WRONG_HOURS("Wrong opening hours", "high", 3),
    OUTDATED_PRICE("Outdated ticket price", "high", 3),
    WRONG_PHOTO("Wrong place photo", "low", 3),
    OTHER("Other problem", "medium", 3)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportIssueBottomSheet(
    viewModel: ReportIssueViewModel,
    pointId: String,
    onDismiss: () -> Unit,
    onSubmit: (ReportCategory, String?) -> Unit
) {
    val strings = LocalStrings.current
    // Immediate dispatch keeps the text field in step with what is being typed.
    val uiState by viewModel.uiState.collectAsState(Dispatchers.Main.immediate)
    val currentOnSubmit by rememberUpdatedState(onSubmit)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ReportIssueEffect.Submit -> currentOnSubmit(effect.category, effect.notes)
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = strings.reportIncorrectDataTitle,
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(16.dp))

            ReportCategory.entries.forEach { category ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = uiState.selectedCategory == category,
                        onClick = { viewModel.onIntent(ReportIssueIntent.SelectCategory(category)) }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(text = category.label, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = "Severity: ${category.severity} | Threshold: ${category.threshold}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = uiState.notes,
                onValueChange = { viewModel.onIntent(ReportIssueIntent.ChangeNotes(it)) },
                label = { Text(strings.additionalNotes) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.onIntent(ReportIssueIntent.Submit) },
                enabled = uiState.selectedCategory != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(strings.sendReport)
            }
        }
    }
}
package com.selfguide.presentation.ui.points

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.selfguide.presentation.strings.LocalStrings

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
    pointId: String,
    onDismiss: () -> Unit,
    onSubmit: (ReportCategory, String?) -> Unit
) {
    val strings = LocalStrings.current
    var selectedCategory by remember { mutableStateOf<ReportCategory?>(null) }
    var notes by remember { mutableStateOf("") }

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
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category }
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
                value = notes,
                onValueChange = { notes = it },
                label = { Text(strings.additionalNotes) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { onSubmit(selectedCategory!!, notes.ifBlank { null }) },
                enabled = selectedCategory != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(strings.sendReport)
            }
        }
    }
}
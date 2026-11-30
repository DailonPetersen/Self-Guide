package com.selfguide.presentation.ui.points

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.selfguide.domain.model.TouristSpot
import com.selfguide.presentation.strings.LocalStrings
import com.selfguide.presentation.strings.SelfGuideStrings

/**
 * A point of a list. A premium point shows a lock and does not open. [showDistance] is off when
 * the distance would not be measured from the user.
 */
@Composable
fun PointCard(
    point: TouristSpot,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
    showDistance: Boolean = true
) {
    val strings = LocalStrings.current
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(point.localizedTitle ?: point.name, style = MaterialTheme.typography.titleMedium)
                point.primaryCategory?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
                point.distanceMeters?.takeIf { showDistance }?.let {
                    Text(formatDistance(it, strings), style = MaterialTheme.typography.bodySmall)
                }
            }
            if (point.isPremium) {
                Text(
                    "🔒",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { contentDescription = strings.lockedPoint }
                )
            }
        }
    }

    if (point.isPremium) {
        Card(modifier = modifier.fillMaxWidth()) { content() }
    } else {
        Card(onClick = { onOpen(point.id) }, modifier = modifier.fillMaxWidth()) { content() }
    }
}

internal fun formatDistance(meters: Long, strings: SelfGuideStrings): String =
    if (meters < 1000) "$meters m"
    else "${meters / 1000}${strings.decimalSeparator}${meters % 1000 / 100} km"

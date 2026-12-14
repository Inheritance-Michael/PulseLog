package com.example.pulselog.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.pulselog.core.model.common.CalibrationStatus
import com.example.pulselog.core.model.insight.InsightSource
import com.example.pulselog.core.model.insight.WeeklyInsight

@Suppress("ParamsComparedByRef")
@Composable
fun ReflectionCard(
    insight: WeeklyInsight?,
    calibration: CalibrationStatus,
    onOpenInsights: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Weekly reflection", style = MaterialTheme.typography.titleMedium)
            if (insight != null) {
                val badge = if (insight.source == InsightSource.ON_DEVICE_AI) "Gemini Nano" else "Smart summary"
                SuggestionChip(onClick = {}, label = { Text(badge) })
                Text(insight.summaryText, maxLines = 4, overflow = TextOverflow.Ellipsis)
                Text(
                    "Processed 100% on this device",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = onOpenInsights) { Text("View insights") }
            } else {
                Text("Unlocks after ${calibration.required} days of check-ins.")
                LinearProgressIndicator(
                    progress = { calibration.daysLogged / calibration.required.toFloat() },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
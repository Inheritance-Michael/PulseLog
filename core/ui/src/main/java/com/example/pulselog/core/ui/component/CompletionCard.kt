package com.example.pulselog.core.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pulselog.core.model.habit.TodaySummary

@Suppress("ParamsComparedByRef")
@Composable
fun CompletionCard(
    summary: TodaySummary,
) {
   val progress by animateFloatAsState(summary.percent / 100f, label = "completion")
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "${summary.done} of ${summary.total} today",
                style = MaterialTheme.typography.labelLarge
            )
            Text("${summary.percent}% daily completion", style = MaterialTheme.typography.headlineMedium)
            LinearProgressIndicator(progress = {progress}, modifier = Modifier.fillMaxWidth())
        }
    }
}
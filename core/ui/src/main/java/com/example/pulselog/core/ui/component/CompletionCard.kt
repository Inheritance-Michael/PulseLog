package com.example.pulselog.core.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.pulselog.core.model.habit.TodaySummary

@Suppress("ParamsComparedByRef")
@Composable
fun CompletionCard(
    summary: TodaySummary,
    modifier: Modifier = Modifier
) {
   val progress by animateFloatAsState(summary.percent / 100f, label = "completion")
    Card(modifier = Modifier.fillMaxWidth()) {
        Column() { }
    }
}
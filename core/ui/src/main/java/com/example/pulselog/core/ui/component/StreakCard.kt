package com.example.pulselog.core.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.pulselog.core.model.common.DashboardHeader
import com.example.pulselog.core.ui.PulseIcons

@Suppress("ParamsComparedByRef")
@Composable
fun StreakCard( header: DashboardHeader, modifier: Modifier = Modifier) {
    Card(modifier= Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(PulseIcons.Streak), contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("${header.streak.current} days · current streak", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Longest: ${header.streak.longest} days",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if(header.completedToday) SuggestionChip(onClick = {}, label = {Text("+1 today")})
        }
    }
    
}
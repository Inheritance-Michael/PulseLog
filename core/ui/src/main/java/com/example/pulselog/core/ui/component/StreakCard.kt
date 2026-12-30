package com.example.pulselog.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pulselog.core.model.common.DashboardHeader
import com.example.pulselog.core.ui.PulseIcons
import com.example.pulselog.core.ui.theme.PulseTheme

@Composable
fun StreakCard(header: DashboardHeader, modifier: Modifier = Modifier) {
    val tokens = PulseTheme.tokens
    PulseCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PulseIconBadge(
                iconRes = PulseIcons.Streak,
                tint = tokens.amber,
                containerColor = tokens.amber.copy(alpha = 0.18f),
                size = 44.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "${header.streak.current} Days",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Current Streak",
                        style = MaterialTheme.typography.titleSmall,
                        color = tokens.amber,
                    )
                }
                Text(
                    text = "Longest: ${header.streak.longest} Days",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (header.completedToday) {
                PulseBadge(
                    text = "+1 today",
                    containerColor = tokens.pillSurface,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    borderColor = tokens.cardBorder,
                )
            }
        }
    }
}

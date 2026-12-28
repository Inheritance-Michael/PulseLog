package com.example.pulselog.core.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pulselog.core.model.habit.TodaySummary
import com.example.pulselog.core.ui.PulseIcons
import com.example.pulselog.core.ui.theme.PulseTheme

@Composable
fun CompletionCard(summary: TodaySummary) {
    val tokens = PulseTheme.tokens
    val progress by animateFloatAsState((summary.percent / 100f).coerceIn(0f, 1f), label = "completion")
    val paceText = when {
        summary.percent >= 100 -> "All Done"
        summary.percent >= 60 -> "Consistent Pace"
        summary.percent > 0 -> "Building Momentum"
        else -> "Ready to Start"
    }

    PulseCard(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle decorative wave & orb matching Stitch mockup
            Canvas(
                modifier = Modifier
                    .matchParentSize(),
            ) {
                val w = size.width
                val h = size.height
                val wavePath = Path().apply {
                    moveTo(w * 0.56f, h)
                    cubicTo(w * 0.66f, h * 0.66f, w * 0.78f, h * 0.85f, w * 0.90f, h * 0.58f)
                    cubicTo(w * 0.95f, h * 0.46f, w * 0.98f, h * 0.55f, w, h * 0.52f)
                    lineTo(w, h)
                    close()
                }
                drawPath(wavePath, color = tokens.mint.copy(alpha = 0.22f))
                drawCircle(
                    color = tokens.mint.copy(alpha = 0.14f),
                    radius = h * 0.20f,
                    center = Offset(w * 0.88f, h * 0.36f),
                )
                drawCircle(
                    color = tokens.mint.copy(alpha = 0.10f),
                    radius = h * 0.08f,
                    center = Offset(w * 0.74f, h * 0.46f),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PulseBadge(
                        text = paceText,
                        containerColor = tokens.amber.copy(alpha = 0.15f),
                        contentColor = tokens.amber,
                        leadingIconRes = PulseIcons.Streak,
                    )
                    Text(
                        text = "${summary.done} of ${summary.total} today",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "${summary.percent}%",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "daily completion",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }

                // Custom rounded mint bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(tokens.pillSurface),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
                Spacer(Modifier.height(2.dp))
            }
        }
    }
}

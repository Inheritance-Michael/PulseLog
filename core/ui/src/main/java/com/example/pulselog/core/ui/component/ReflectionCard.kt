package com.example.pulselog.core.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.pulselog.core.model.common.CalibrationStatus
import com.example.pulselog.core.model.insight.InsightSource
import com.example.pulselog.core.model.insight.WeeklyInsight
import com.example.pulselog.core.ui.PulseIcons
import com.example.pulselog.core.ui.theme.PulseTheme

@Composable
fun ReflectionCard(
    insight: WeeklyInsight?,
    calibration: CalibrationStatus,
    onOpenInsights: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = PulseTheme.tokens
    PulseCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PulseIconBadge(
                        iconRes = PulseIcons.Sparkles,
                        tint = if (insight != null) tokens.sky else tokens.amber,
                        size = 32.dp,
                        iconSize = 17.dp,
                    )
                    Text(
                        text = if (insight != null) "On-Device AI Reflection" else "Gemini Nano Synthesis",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (insight != null) {
                    val isAi = insight.source == InsightSource.ON_DEVICE_AI
                    PulseBadge(
                        text = if (isAi) "Gemini Nano" else "Smart summary",
                        containerColor = if (isAi) tokens.sky.copy(alpha = 0.16f) else tokens.deepTeal,
                        contentColor = if (isAi) tokens.sky else tokens.mint,
                        leadingDotColor = if (isAi) tokens.sky else tokens.mint,
                    )
                } else {
                    PulseBadge(
                        text = "Awaiting Day ${calibration.required}",
                        containerColor = tokens.pillSurface,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        borderColor = tokens.cardBorder,
                    )
                }
            }

            if (insight != null) {
                Text(
                    text = "“${insight.summaryText}”",
                    style = MaterialTheme.typography.bodyLarge,
                    fontStyle = FontStyle.Italic,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Processed 100% locally",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Surface(
                        onClick = onOpenInsights,
                        shape = CircleShape,
                        color = tokens.pillSurface,
                        border = BorderStroke(1.dp, tokens.cardBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "View Insights",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Icon(
                                painter = painterResource(PulseIcons.ArrowForward),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = "Once you track your first ${calibration.required} days of check-ins, PulseLog will synthesize your personal weekly pattern here. Nothing leaves your device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Calibration status",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "${calibration.daysLogged} / ${calibration.required} Days logged",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    val fraction = (calibration.daysLogged / calibration.required.toFloat()).coerceIn(0f, 1f)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(tokens.pillSurface),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(fraction)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                    }
                }
            }
        }
    }
}

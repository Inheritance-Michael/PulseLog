package com.example.pulselog.core.ui.component

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.pulselog.core.model.habit.HabitBlueprint
import com.example.pulselog.core.model.habit.HabitBlueprints
import com.example.pulselog.core.ui.PulseIcons
import com.example.pulselog.core.ui.R
import com.example.pulselog.core.ui.iconRes
import com.example.pulselog.core.ui.theme.PulseTheme

@Composable
fun EmptyHabits(onNewHabit: () -> Unit) {
    PulseCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.nothing_scheduled_today),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = onNewHabit, shape = CircleShape) {
                Text(stringResource(R.string.empty_create_habit))
            }
        }
    }
}

@Composable
fun FirstRunHabits(
    onNewHabit: () -> Unit,
    onAdoptBlueprint: (HabitBlueprint) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = PulseTheme.tokens
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Honest Zero-Network Promise card
        PulseCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    PulseIconBadge(
                        iconRes = PulseIcons.Shield,
                        tint = tokens.mint,
                        containerColor = tokens.deepTeal,
                        size = 42.dp,
                        circle = false,
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Zero-Network Promise",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            PulseBadge(
                                text = "Room DB",
                                containerColor = tokens.deepTeal,
                                contentColor = tokens.mint,
                            )
                        }
                        Text(
                            text = "PulseLog declares no INTERNET permission. All habits, logs, and reflections stay locally on this device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MiniFeatureTile(
                        iconRes = PulseIcons.Sparkles,
                        tint = tokens.amber,
                        title = "On-Device AI",
                        subtitle = "Local summaries",
                        modifier = Modifier.weight(1f),
                    )
                    MiniFeatureTile(
                        iconRes = PulseIcons.Widgets,
                        tint = tokens.sky,
                        title = "Glance Widget",
                        subtitle = "Instant toggle",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Dashed circle hero empty card
        PulseCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(modifier = Modifier.size(96.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                        drawCircle(
                            color = tokens.cardBorder,
                            style = Stroke(width = 2.dp.toPx(), pathEffect = dash),
                        )
                        drawCircle(
                            color = tokens.mint.copy(alpha = 0.25f),
                            radius = size.minDimension * 0.36f,
                            style = Stroke(width = 1.5.dp.toPx(), pathEffect = dash),
                        )
                    }
                    PulseIconBadge(
                        iconRes = PulseIcons.Sprout,
                        tint = tokens.mint,
                        containerColor = tokens.deepTeal,
                        size = 54.dp,
                        iconSize = 28.dp,
                    )
                }
                Text(
                    text = "No habits logged yet",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "A small rhythm repeated daily compounds into remarkable clarity. Start with 1 to 3 essentials.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Button(onClick = onNewHabit, shape = CircleShape) {
                    Text(stringResource(R.string.first_run_cta))
                }
            }
        }

        // Starter Blueprints section
        Column(modifier = Modifier.padding(top = 4.dp)) {
            Text(
                text = "Starter Blueprints",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Tap to immediately adopt into today's timeline",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        HabitBlueprints.all.forEach { blueprint ->
            BlueprintRow(blueprint = blueprint, onAdd = { onAdoptBlueprint(blueprint) })
        }
    }
}

@Composable
private fun MiniFeatureTile(
    iconRes: Int,
    tint: Color,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    val tokens = PulseTheme.tokens
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = tokens.recessedSurface,
        border = BorderStroke(1.dp, tokens.cardBorder),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PulseIconBadge(iconRes = iconRes, tint = tint, size = 28.dp, iconSize = 15.dp, circle = false)
            Column {
                Text(title, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun BlueprintRow(blueprint: HabitBlueprint, onAdd: () -> Unit) {
    val tokens = PulseTheme.tokens
    val accent = Color(blueprint.accent.argb)
    val goalText = if (blueprint.goal.unit.isNotBlank()) {
        "${blueprint.goal.target} ${blueprint.goal.unit}"
    } else {
        "${blueprint.goal.target}"
    }

    PulseCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PulseIconBadge(
                iconRes = blueprint.glyph.iconRes(),
                tint = accent,
                containerColor = accent.copy(alpha = 0.16f),
                size = 44.dp,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = blueprint.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    PulseBadge(
                        text = goalText,
                        containerColor = accent.copy(alpha = 0.16f),
                        contentColor = accent,
                    )
                }
                Text(
                    text = blueprint.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                onClick = onAdd,
                shape = CircleShape,
                color = tokens.pillSurface,
                border = BorderStroke(1.dp, tokens.cardBorder),
            ) {
                Text(
                    text = "+ Add",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }
    }
}
